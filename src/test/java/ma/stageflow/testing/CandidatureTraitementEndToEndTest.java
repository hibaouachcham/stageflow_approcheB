package ma.stageflow.testing;

import ma.stageflow.application.command.OffreCommand;
import ma.stageflow.application.service.CandidatureService;
import ma.stageflow.application.service.OffreExamenService;
import ma.stageflow.application.service.OffreService;
import ma.stageflow.domain.candidature.Candidature;
import ma.stageflow.domain.offer.Offre;
import ma.stageflow.persistence.repository.CandidatureRepository;
import ma.stageflow.persistence.repository.OffreRepository;
import ma.stageflow.persistence.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** HTTP and Spring Security coverage for US-06 CA01 to CA04 using an isolated H2 database. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.url=jdbc:h2:mem:stageflow_candidature_traitement_e2e;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE")
@ActiveProfiles("test")
class CandidatureTraitementEndToEndTest {
    private static final Pattern CSRF_INPUT = Pattern.compile("name=\"_csrf\"[^>]*value=\"([^\"]+)\"");

    @LocalServerPort
    private int port;

    @Value("${stageflow.demo.users.tuteur-alpha.password}")
    private String alphaPassword;

    @Value("${stageflow.demo.users.tuteur-beta.password}")
    private String betaPassword;

    @Value("${stageflow.demo.users.etudiant-info.password}")
    private String studentPassword;

    private final OffreService offers;
    private final OffreExamenService offerReview;
    private final CandidatureService applications;
    private final CandidatureRepository candidatureRepository;
    private final OffreRepository offerRepository;
    private final UserRepository users;
    private final JdbcTemplate jdbc;

    @Autowired
    CandidatureTraitementEndToEndTest(OffreService offers, OffreExamenService offerReview,
                                     CandidatureService applications, CandidatureRepository candidatureRepository,
                                     OffreRepository offerRepository, UserRepository users, JdbcTemplate jdbc) {
        this.offers = offers;
        this.offerReview = offerReview;
        this.applications = applications;
        this.candidatureRepository = candidatureRepository;
        this.offerRepository = offerRepository;
        this.users = users;
        this.jdbc = jdbc;
    }

    @Test
    void alphaTutorSeesOnlyOwnCompanyApplicationAndCanProcessItWithCsrf() throws Exception {
        Candidature alpha = createApplication("tuteur-alpha", "INFO");
        Candidature beta = createApplication("tuteur-beta", "RESEAUX");
        Session alphaSession = login("tuteur-alpha", alphaPassword);

        HttpResponse<String> list = get(alphaSession, "/tuteur/candidatures");

        assertEquals(200, list.statusCode());
        assertTrue(list.body().contains(alpha.getId().toString()));
        assertFalse(list.body().contains(beta.getId().toString()));
        assertTrue(list.body().contains("Candidatures"));

        String path = "/tuteur/candidatures/" + alpha.getId() + "/traiter";
        HttpResponse<String> form = get(alphaSession, "/tuteur/candidatures/" + alpha.getId());
        assertTrue(form.body().contains("<label"), "form controls must have labels for keyboard use");
        assertTrue(form.body().contains("<button"), "form must expose a keyboard-operable submit button");
        assertTrue(form.body().contains("En étude") || form.body().contains("retenue"),
                "status choices and labels must be presented in French");
        HttpResponse<String> first = post(alphaSession, path, csrfToken(form.body()),
                "statut", "EN_ETUDE");
        assertTrue(isRedirect(first.statusCode()));
        HttpResponse<String> secondForm = get(alphaSession, "/tuteur/candidatures/" + alpha.getId());
        HttpResponse<String> second = post(alphaSession, path, csrfToken(secondForm.body()),
                "statut", "RETENUE");
        assertTrue(isRedirect(second.statusCode()));
        assertEquals("RETENUE", candidatureRepository.findById(alpha.getId()).orElseThrow().getStatut().name());
        assertEquals(2, historyCount(alpha.getId()));
    }

    @Test
    void rejectsWrongCompanyWrongRoleAnonymousMissingCsrfAndInvalidTransitionsWithoutChanges() throws Exception {
        Candidature alpha = createApplication("tuteur-alpha", "INFO");
        Session betaSession = login("tuteur-beta", betaPassword);
        Session studentSession = login("etudiant-info", studentPassword);
        String path = "/tuteur/candidatures/" + alpha.getId() + "/traiter";
        long historyBefore = historyCount(alpha.getId());

        HttpResponse<String> betaList = get(betaSession, "/tuteur/candidatures");
        assertFalse(betaList.body().contains(alpha.getId().toString()));
        HttpResponse<String> wrongCompany = postWithCsrf(betaSession, path, "EN_ETUDE");
        HttpResponse<String> wrongRole = get(studentSession, "/tuteur/candidatures");
        HttpResponse<String> anonymous = get(newSession(), "/tuteur/candidatures");
        HttpResponse<String> missingCsrf = postWithoutCsrf(betaSession, path, "EN_ETUDE");
        HttpResponse<String> invalidTransition = postWithCsrf(login("tuteur-alpha", alphaPassword), path,
                "RETENUE");

        assertTrue(wrongCompany.statusCode() == 403 || wrongCompany.statusCode() == 404);
        assertTrue(wrongRole.statusCode() == 403 || isRedirect(wrongRole.statusCode()));
        assertTrue(isRedirect(anonymous.statusCode()));
        assertEquals(403, missingCsrf.statusCode());
        assertEquals(400, invalidTransition.statusCode());
        assertTrue(invalidTransition.body().contains("transition")
                || invalidTransition.body().contains("Transition"));
        assertEquals("SOUMISE", candidatureRepository.findById(alpha.getId()).orElseThrow().getStatut().name());
        assertEquals(historyBefore, historyCount(alpha.getId()));
    }

    @Test
    void rejectsTransitionsFromReviewTerminalAndWithdrawnStatusesWithoutHistory() throws Exception {
        Candidature reviewed = createApplication("tuteur-alpha", "INFO");
        jdbc.update("update candidatures set statut = 'EN_ETUDE' where id = ?", reviewed.getId());
        Candidature accepted = createApplication("tuteur-alpha", "INFO");
        jdbc.update("update candidatures set statut = 'RETENUE' where id = ?", accepted.getId());
        Candidature refused = createApplication("tuteur-alpha", "INFO");
        jdbc.update("update candidatures set statut = 'REFUSEE' where id = ?", refused.getId());
        Candidature withdrawn = createApplication("tuteur-alpha", "INFO");
        jdbc.update("update candidatures set statut = 'RETIREE' where id = ?", withdrawn.getId());
        Session tutor = login("tuteur-alpha", alphaPassword);

        assertRejectedWithoutHistory(tutor, reviewed, "SOUMISE");
        for (String status : List.of("SOUMISE", "EN_ETUDE", "RETENUE", "REFUSEE")) {
            assertRejectedWithoutHistory(tutor, accepted, status);
            assertRejectedWithoutHistory(tutor, refused, status);
        }
        assertRejectedWithoutHistory(tutor, withdrawn, "EN_ETUDE");
        UUID missing = UUID.randomUUID();
        HttpResponse<String> missingResponse = postWithCsrf(tutor,
                "/tuteur/candidatures/" + missing + "/traiter", "EN_ETUDE");
        assertTrue(missingResponse.statusCode() == 404 || missingResponse.statusCode() == 400);
        assertEquals(0, historyCount(missing));
    }

    private void assertRejectedWithoutHistory(Session tutor, Candidature application, String status)
            throws Exception {
        long before = historyCount(application.getId());
        String originalStatus = candidatureRepository.findById(application.getId()).orElseThrow().getStatut().name();
        HttpResponse<String> response = postWithCsrf(tutor,
                "/tuteur/candidatures/" + application.getId() + "/traiter", status);
        assertFalse(isRedirect(response.statusCode()));
        assertEquals(before, historyCount(application.getId()));
        assertEquals(originalStatus,
                candidatureRepository.findById(application.getId()).orElseThrow().getStatut().name());
    }

    private Candidature createApplication(String tutorLogin, String program) {
        String suffix = UUID.randomUUID().toString();
        Offre offer = offers.creerOffre(actor(tutorLogin),
                new OffreCommand("US06 E2E " + suffix, "Description " + suffix, program, 12, "Rabat", 1));
        offers.soumettreBrouillon(actor(tutorLogin), offer.getId());
        offerReview.publier(actor("RESEAUX".equals(program) ? "responsable-reseaux" : "responsable-info"),
                offer.getId());
        Offre persistedOffer = offerRepository.findById(offer.getId()).orElseThrow();
        return applications.candidater(users.findByLogin("etudiant-" + program.toLowerCase()).orElseThrow().getId(),
                persistedOffer.getId(), "Lettre fictive " + suffix);
    }

    private org.springframework.security.core.Authentication actor(String login) {
        String role = login.startsWith("responsable") ? "RESPONSABLE" : "TUTEUR";
        return org.springframework.security.authentication.UsernamePasswordAuthenticationToken.authenticated(
                login, "unused", List.of(() -> "ROLE_" + role));
    }

    private long historyCount(UUID id) {
        return jdbc.queryForObject("select count(*) from historique_statuts_candidature where candidature_id = ?",
                Long.class, id);
    }

    private Session login(String username, String password) throws Exception {
        Session session = newSession();
        HttpResponse<String> loginPage = get(session, "/login");
        HttpResponse<String> response = post(session, "/login", csrfToken(loginPage.body()),
                "username", username, "password", password);
        assertTrue(isRedirect(response.statusCode()));
        return session;
    }

    private HttpResponse<String> postWithCsrf(Session session, String path, String status) throws Exception {
        HttpResponse<String> home = get(session, "/accueil");
        return post(session, path, csrfToken(home.body()), "statut", status);
    }

    private HttpResponse<String> postWithoutCsrf(Session session, String path, String status) throws Exception {
        String body = "statut=" + encode(status);
        return session.client().send(request(path).header("Content-Type", "application/x-www-form-urlencoded")
                        .POST(HttpRequest.BodyPublishers.ofString(body)).build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private Session newSession() {
        CookieManager cookies = new CookieManager(null, CookiePolicy.ACCEPT_ALL);
        HttpClient client = HttpClient.newBuilder().cookieHandler(cookies)
                .followRedirects(HttpClient.Redirect.NEVER).build();
        return new Session(client);
    }

    private HttpResponse<String> get(Session session, String path) throws Exception {
        return session.client().send(request(path).GET().build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> post(Session session, String path, String csrf, String... fields) throws Exception {
        StringBuilder body = new StringBuilder("_csrf=").append(encode(csrf));
        for (int index = 0; index < fields.length; index += 2) {
            body.append('&').append(encode(fields[index])).append('=').append(encode(fields[index + 1]));
        }
        return session.client().send(request(path).header("Content-Type", "application/x-www-form-urlencoded")
                        .POST(HttpRequest.BodyPublishers.ofString(body.toString())).build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
    }

    private String csrfToken(String html) {
        Matcher matcher = CSRF_INPUT.matcher(html);
        assertTrue(matcher.find(), "form must expose a CSRF token");
        return matcher.group(1);
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private boolean isRedirect(int status) {
        return status >= 300 && status < 400;
    }

    private record Session(HttpClient client) {
    }
}
