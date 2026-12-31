package ma.stageflow.testing;

import ma.stageflow.application.command.OffreCommand;
import ma.stageflow.application.service.OffreExamenService;
import ma.stageflow.application.service.OffreService;
import ma.stageflow.domain.candidature.Candidature;
import ma.stageflow.domain.offer.Offre;
import ma.stageflow.domain.user.User;
import ma.stageflow.persistence.repository.CandidatureRepository;
import ma.stageflow.persistence.repository.OffreRepository;
import ma.stageflow.persistence.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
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

/** Real HTTP and Spring Security coverage for US-05 CA01 to CA04. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.url=jdbc:h2:mem:stageflow_candidature_e2e;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE")
@ActiveProfiles("test")
class CandidatureEndToEndTest {
    private static final Pattern CSRF_INPUT = Pattern.compile("name=\"_csrf\"[^>]*value=\"([^\"]+)\"");

    @LocalServerPort
    private int port;

    @Value("${stageflow.demo.users.etudiant-info.password}")
    private String studentPassword;

    private final OffreService tutorOffers;
    private final OffreExamenService managerOffers;
    private final OffreRepository offers;
    private final CandidatureRepository applications;
    private final UserRepository users;
    private final JdbcTemplate jdbc;

    @Autowired
    CandidatureEndToEndTest(OffreService tutorOffers, OffreExamenService managerOffers,
                            OffreRepository offers, CandidatureRepository applications,
                            UserRepository users, JdbcTemplate jdbc) {
        this.tutorOffers = tutorOffers;
        this.managerOffers = managerOffers;
        this.offers = offers;
        this.applications = applications;
        this.users = users;
        this.jdbc = jdbc;
    }

    @BeforeEach
    void clearApplications() {
        applications.deleteAllInBatch();
    }

    @Test
    void ca01StudentCanSubmitMotivationLetterAndBlankLetterShowsFrenchError() throws Exception {
        Offre offer = createAndPublish("INFO");
        Session student = login();
        String formPath = "/etudiant/offres/" + offer.getId() + "/candidater";
        HttpResponse<String> form = get(student, formPath);

        HttpResponse<String> valid = post(student, formPath, csrfToken(form.body()),
                "lettreMotivation", "Je souhaite effectuer ce stage.");
        assertTrue(valid.statusCode() >= 300 && valid.statusCode() < 400);
        assertTrue(applications.findAll().stream().anyMatch(candidate ->
                candidate.getOffre().getId().equals(offer.getId())
                        && "Je souhaite effectuer ce stage.".equals(candidate.getLettreMotivation())));

        Offre secondOffer = createAndPublish("INFO");
        String secondFormPath = "/etudiant/offres/" + secondOffer.getId() + "/candidater";
        HttpResponse<String> secondForm = get(student, secondFormPath);
        HttpResponse<String> blank = post(student, secondFormPath, csrfToken(secondForm.body()),
                "lettreMotivation", "   ");
        assertFalse(isRedirect(blank.statusCode()), "blank letter must remain on the form");
        assertTrue(blank.body().contains("lettre") || blank.body().contains("motivation"));
        assertFalse(applications.findAll().stream().anyMatch(candidate ->
                candidate.getOffre().getId().equals(secondOffer.getId())));
    }

    @Test
    void ca02StudentCannotApplyToUnpublishedOrForeignProgramOffer() throws Exception {
        Offre draft = createDraft("INFO");
        Offre foreign = createAndPublish("RESEAUX");
        Session student = login();
        long before = applications.count();

        HttpResponse<String> draftResponse = postApplication(student, draft.getId(), "Motivation");
        HttpResponse<String> foreignResponse = postApplication(student, foreign.getId(), "Motivation");

        assertFalse(isRedirect(draftResponse.statusCode()), "unpublished offer must be rejected");
        assertFalse(isRedirect(foreignResponse.statusCode()), "foreign-program offer must be rejected");
        assertEquals(before, applications.count());
    }

    @Test
    void ca03RepeatedSubmissionIsRejectedWithoutCreatingAnotherApplication() throws Exception {
        Offre offer = createAndPublish("INFO");
        Session student = login();

        HttpResponse<String> first = postApplication(student, offer.getId(), "Première lettre");
        HttpResponse<String> repeated = postApplication(student, offer.getId(), "Deuxième lettre");

        assertTrue(first.statusCode() >= 300 && first.statusCode() < 400);
        assertFalse(isRedirect(repeated.statusCode()), "repeated application must be rejected");
        UUID studentId = users.findByLogin("etudiant-info").orElseThrow().getId();
        Long persistedCount = jdbc.queryForObject(
                "select count(*) from candidatures where etudiant_id = ? and offre_id = ?",
                Long.class, studentId, offer.getId());
        assertEquals(1L, persistedCount);
    }

    @Test
    void ca04FiveActiveApplicationsAreAllowedButSixthIsRejectedAndTerminalStatesAreIgnored()
            throws Exception {
        User student = users.findByLogin("etudiant-info").orElseThrow();
        List<Offre> existing = List.of(createAndPublish("INFO"), createAndPublish("INFO"),
                createAndPublish("INFO"), createAndPublish("INFO"));
        for (int index = 0; index < existing.size(); index++) {
            applications.saveAndFlush(new Candidature(student, existing.get(index), "Lettre active " + index));
        }
        Candidature refused = applications.saveAndFlush(new Candidature(student,
                createAndPublish("INFO"), "Lettre refusée"));
        Candidature withdrawn = applications.saveAndFlush(new Candidature(student,
                createAndPublish("INFO"), "Lettre retirée"));
        jdbc.update("update candidatures set statut = ? where id = ?", "REFUSEE", refused.getId());
        jdbc.update("update candidatures set statut = ? where id = ?", "RETIREE", withdrawn.getId());

        Offre fifthOffer = createAndPublish("INFO");
        Offre sixthOffer = createAndPublish("INFO");
        Session session = login();
        HttpResponse<String> fifth = postApplication(session, fifthOffer.getId(), "Cinquième active");
        HttpResponse<String> sixth = postApplication(session, sixthOffer.getId(), "Sixième active");

        assertTrue(fifth.statusCode() >= 300 && fifth.statusCode() < 400);
        assertFalse(isRedirect(sixth.statusCode()), "sixth active application must be rejected");
        UUID studentId = student.getId();
        assertTrue(applications.existsByEtudiant_IdAndOffre_Id(studentId, fifthOffer.getId()));
        assertFalse(applications.existsByEtudiant_IdAndOffre_Id(studentId, sixthOffer.getId()));
    }

    private Offre createAndPublish(String programId) {
        Offre offer = createDraft(programId);
        tutorOffers.soumettreBrouillon(actor("tuteur-alpha", "TUTEUR"), offer.getId());
        managerOffers.publier(actor("RESEAUX".equals(programId)
                ? "responsable-reseaux" : "responsable-info", "RESPONSABLE"), offer.getId());
        return offers.findById(offer.getId()).orElseThrow();
    }

    private Offre createDraft(String programId) {
        String marker = UUID.randomUUID().toString();
        return tutorOffers.creerOffre(actor("tuteur-alpha", "TUTEUR"),
                new OffreCommand("US05 E2E " + marker, "Description " + marker,
                        programId, 12, "Rabat", 1));
    }

    private HttpResponse<String> postApplication(Session session, UUID offerId, String letter) throws Exception {
        String path = "/etudiant/offres/" + offerId + "/candidater";
        HttpResponse<String> form = get(session, path);
        return post(session, path, csrfToken(form.body()), "lettreMotivation", letter);
    }

    private org.springframework.security.core.Authentication actor(String login, String role) {
        return org.springframework.security.authentication.UsernamePasswordAuthenticationToken.authenticated(
                login, "unused", List.of(() -> "ROLE_" + role));
    }

    private Session login() throws Exception {
        Session session = newSession();
        HttpResponse<String> loginPage = get(session, "/login");
        HttpResponse<String> response = post(session, "/login", csrfToken(loginPage.body()),
                "username", "etudiant-info", "password", studentPassword);
        assertTrue(response.statusCode() >= 300 && response.statusCode() < 400);
        return session;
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
        HttpRequest request = request(path).header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString())).build();
        return session.client().send(request, HttpResponse.BodyHandlers.ofString());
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
