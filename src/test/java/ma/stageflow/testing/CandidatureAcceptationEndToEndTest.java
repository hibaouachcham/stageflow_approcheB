package ma.stageflow.testing;

import ma.stageflow.application.command.OffreCommand;
import ma.stageflow.application.service.CandidatureService;
import ma.stageflow.application.service.CandidatureTraitementService;
import ma.stageflow.application.service.OffreExamenService;
import ma.stageflow.application.service.OffreService;
import ma.stageflow.domain.candidature.Candidature;
import ma.stageflow.domain.candidature.StatutCandidature;
import ma.stageflow.domain.offer.Offre;
import ma.stageflow.domain.offer.StatutOffre;
import ma.stageflow.domain.user.User;
import ma.stageflow.persistence.repository.CandidatureRepository;
import ma.stageflow.persistence.repository.OffreRepository;
import ma.stageflow.persistence.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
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
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Real HTTP and Spring Security coverage for US-07 CA01 to CA06. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.url=jdbc:h2:mem:stageflow_candidature_acceptation_e2e;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE")
@ActiveProfiles("test")
class CandidatureAcceptationEndToEndTest {
    private static final Pattern CSRF_INPUT = Pattern.compile("name=\"_csrf\"[^>]*value=\"([^\"]+)\"");

    @LocalServerPort
    private int port;

    @Value("${stageflow.demo.users.etudiant-info.password}")
    private String infoStudentPassword;

    @Value("${stageflow.demo.users.tuteur-alpha.password}")
    private String tutorAlphaPassword;

    private final OffreService tuteurOffres;
    private final OffreExamenService responsableOffres;
    private final CandidatureService depot;
    private final CandidatureTraitementService traitement;
    private final CandidatureRepository candidatures;
    private final OffreRepository offres;
    private final UserRepository utilisateurs;
    private final JdbcTemplate jdbc;

    @Autowired
    CandidatureAcceptationEndToEndTest(OffreService tuteurOffres,
            OffreExamenService responsableOffres, CandidatureService depot,
            CandidatureTraitementService traitement, CandidatureRepository candidatures,
            OffreRepository offres, UserRepository utilisateurs, JdbcTemplate jdbc) {
        this.tuteurOffres = tuteurOffres;
        this.responsableOffres = responsableOffres;
        this.depot = depot;
        this.traitement = traitement;
        this.candidatures = candidatures;
        this.offres = offres;
        this.utilisateurs = utilisateurs;
        this.jdbc = jdbc;
    }

    @BeforeEach
    void clearApplicationsAndApplicationHistory() {
        jdbc.update("delete from historique_statuts_candidature");
        candidatures.deleteAllInBatch();
    }

    @Test
    void ca01ToCa04AndCa06StudentAcceptsRetainedApplicationAndSeesPersistedEffects() throws Exception {
        User student = student("etudiant-info");
        Offre selectedOffer = createPublishedOffer("INFO", 1);
        Candidature selected = createRetained(student, selectedOffer);
        Offre otherOffer = createPublishedOffer("INFO", 1);
        Candidature otherActive = depot.candidater(student.getId(), otherOffer.getId(), "Autre candidature de test.");
        Session session = login("etudiant-info", infoStudentPassword);
        String listPath = "/etudiant/candidatures";

        HttpResponse<String> list = get(session, listPath);
        assertEquals(200, list.statusCode());
        assertTrue(list.body().contains(selected.getId().toString()));
        assertTrue(list.body().contains("Accepter"));
        HttpResponse<String> response = post(session,
                listPath + "/" + selected.getId() + "/accepter", csrfToken(list.body()));

        assertTrue(isRedirect(response.statusCode()));
        Candidature selectedAfter = candidatures.findById(selected.getId()).orElseThrow();
        assertTrue(selectedAfter.isPosteAttribue());
        assertEquals(StatutCandidature.RETENUE, selectedAfter.getStatut());
        assertEquals(StatutCandidature.RETIREE,
                candidatures.findById(otherActive.getId()).orElseThrow().getStatut());
        assertEquals(ma.stageflow.domain.offer.StatutOffre.POURVUE,
                offres.findById(selectedOffer.getId()).orElseThrow().getStatut());
        assertCandidatureHistory(otherActive.getId(), "SOUMISE", "RETIREE", "etudiant-info");
        assertOfferHistory(selectedOffer.getId(), "PUBLIEE", "POURVUE", "etudiant-info");
    }

    @Test
    void ca05StudentCannotAcceptForeignOrNonRetainedApplication() throws Exception {
        User networkStudent = student("etudiant-reseaux");
        Offre networkOffer = createPublishedOffer("RESEAUX", 1);
        Candidature foreign = createRetained(networkStudent, networkOffer);
        User infoStudent = student("etudiant-info");
        Offre infoOffer = createPublishedOffer("INFO", 1);
        Candidature submitted = depot.candidater(infoStudent.getId(), infoOffer.getId(), "Lettre de test.");
        Session infoSession = login("etudiant-info", infoStudentPassword);
        long foreignHistoryBefore = historyCount(foreign.getId(), null, null);
        long submittedHistoryBefore = historyCount(submitted.getId(), null, null);
        HttpResponse<String> home = get(infoSession, "/accueil");
        assertEquals(200, home.statusCode());
        String csrf = csrfToken(home.body());

        HttpResponse<String> foreignResponse = post(infoSession,
                "/etudiant/candidatures/" + foreign.getId() + "/accepter", csrf);
        HttpResponse<String> submittedResponse = post(infoSession,
                "/etudiant/candidatures/" + submitted.getId() + "/accepter", csrf);

        assertEquals(404, foreignResponse.statusCode(), "foreign candidature must not be disclosed");
        assertEquals(400, submittedResponse.statusCode(), "non-retained candidature is a functional refusal");
        assertFalse(candidatures.findById(foreign.getId()).orElseThrow().isPosteAttribue());
        assertFalse(candidatures.findById(submitted.getId()).orElseThrow().isPosteAttribue());
        assertEquals(StatutCandidature.RETENUE, candidatures.findById(foreign.getId()).orElseThrow().getStatut());
        assertEquals(StatutCandidature.SOUMISE, candidatures.findById(submitted.getId()).orElseThrow().getStatut());
        assertEquals(foreignHistoryBefore, historyCount(foreign.getId(), null, null));
        assertEquals(submittedHistoryBefore, historyCount(submitted.getId(), null, null));
    }

    @Test
    void authenticatedNonStudentCannotAcceptRetainedApplication() throws Exception {
        User student = student("etudiant-info");
        Offre offer = createPublishedOffer("INFO", 1);
        Candidature retained = createRetained(student, offer);
        long historyBefore = historyCount(retained.getId(), null, null);
        Session tutorSession = login("tuteur-alpha", tutorAlphaPassword);
        HttpResponse<String> home = get(tutorSession, "/accueil");
        assertEquals(200, home.statusCode());

        HttpResponse<String> response = post(tutorSession,
                "/etudiant/candidatures/" + retained.getId() + "/accepter", csrfToken(home.body()));

        assertTrue(response.statusCode() == 403 || response.statusCode() == 404,
                "an authenticated non-student must be denied");
        Candidature after = candidatures.findById(retained.getId()).orElseThrow();
        assertFalse(after.isPosteAttribue());
        assertEquals(StatutCandidature.RETENUE, after.getStatut());
        assertEquals(StatutOffre.PUBLIEE, offres.findById(offer.getId()).orElseThrow().getStatut());
        assertEquals(historyBefore, historyCount(retained.getId(), null, null));
    }

    @Test
    void csrfIsRequiredAndMissingTokenDoesNotMutateApplication() throws Exception {
        User student = student("etudiant-info");
        Offre offer = createPublishedOffer("INFO", 1);
        Candidature selected = createRetained(student, offer);
        Session session = login("etudiant-info", infoStudentPassword);

        HttpResponse<String> response = postWithoutCsrf(session,
                "/etudiant/candidatures/" + selected.getId() + "/accepter");

        assertEquals(403, response.statusCode());
        assertFalse(candidatures.findById(selected.getId()).orElseThrow().isPosteAttribue());
        assertEquals(StatutCandidature.RETENUE, candidatures.findById(selected.getId()).orElseThrow().getStatut());
    }

    private Offre createPublishedOffer(String program, int positions) {
        String marker = UUID.randomUUID().toString();
        Offre offer = tuteurOffres.creerOffre(actor("tuteur-alpha", "TUTEUR"),
                new OffreCommand("US07 E2E " + marker, "Description " + marker,
                        program, 12, "Rabat", positions));
        tuteurOffres.soumettreBrouillon(actor("tuteur-alpha", "TUTEUR"), offer.getId());
        responsableOffres.publier(actor("RESEAUX".equals(program)
                ? "responsable-reseaux" : "responsable-info", "RESPONSABLE"), offer.getId());
        return offres.findById(offer.getId()).orElseThrow();
    }

    private Candidature createRetained(User student, Offre offer) {
        Candidature application = depot.candidater(student.getId(), offer.getId(), "Lettre de motivation E2E.");
        traitement.traiter(actor("tuteur-alpha", "TUTEUR"), application.getId(), StatutCandidature.EN_ETUDE);
        traitement.traiter(actor("tuteur-alpha", "TUTEUR"), application.getId(), StatutCandidature.RETENUE);
        return candidatures.findById(application.getId()).orElseThrow();
    }

    private User student(String login) {
        return utilisateurs.findByLogin(login).orElseThrow();
    }

    private Authentication actor(String login, String role) {
        return UsernamePasswordAuthenticationToken.authenticated(login, "unused",
                List.of(new SimpleGrantedAuthority("ROLE_" + role)));
    }

    private Session login(String login, String password) throws Exception {
        Session session = newSession();
        HttpResponse<String> loginPage = get(session, "/login");
        HttpResponse<String> response = post(session, "/login", csrfToken(loginPage.body()),
                "username", login, "password", password);
        assertTrue(isRedirect(response.statusCode()));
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

    private HttpResponse<String> postWithoutCsrf(Session session, String path) throws Exception {
        HttpRequest request = request(path).header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString("")).build();
        return session.client().send(request, HttpResponse.BodyHandlers.ofString());
    }

    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
    }

    private String csrfToken(String html) {
        Matcher matcher = CSRF_INPUT.matcher(html);
        assertTrue(matcher.find(), "the application form should expose a CSRF token");
        return matcher.group(1);
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private boolean isRedirect(int status) {
        return status >= 300 && status < 400;
    }

    private long historyCount(UUID applicationId, String oldStatus, String newStatus) {
        if (oldStatus == null) {
            return jdbc.queryForObject(
                    "select count(*) from historique_statuts_candidature where candidature_id = ?",
                    Long.class, applicationId);
        }
        return jdbc.queryForObject("select count(*) from historique_statuts_candidature "
                        + "where candidature_id = ? and ancien_statut = ? and nouveau_statut = ?",
                Long.class, applicationId, oldStatus, newStatus);
    }

    private void assertCandidatureHistory(UUID applicationId, String oldStatus,
                                          String newStatus, String actorLogin) {
        List<Map<String, Object>> rows = jdbc.queryForList(
                "select h.ancien_statut, h.nouveau_statut, h.date_heure, u.login "
                        + "from historique_statuts_candidature h join utilisateurs u on u.id = h.auteur_id "
                        + "where h.candidature_id = ? and h.ancien_statut = ? and h.nouveau_statut = ?",
                applicationId, oldStatus, newStatus);
        assertEquals(1, rows.size());
        assertNotNull(rows.getFirst().get("DATE_HEURE"));
        assertEquals(actorLogin, rows.getFirst().get("LOGIN"));
    }

    private void assertOfferHistory(UUID offerId, String oldStatus, String newStatus, String actorLogin) {
        List<Map<String, Object>> rows = jdbc.queryForList(
                "select h.ancien_statut, h.nouveau_statut, h.date_heure, u.login "
                        + "from historique_statuts_offre h join utilisateurs u on u.id = h.auteur_id "
                        + "where h.offre_id = ? and h.ancien_statut = ? and h.nouveau_statut = ?",
                offerId, oldStatus, newStatus);
        assertEquals(1, rows.size());
        assertNotNull(rows.getFirst().get("DATE_HEURE"));
        assertEquals(actorLogin, rows.getFirst().get("LOGIN"));
    }

    private record Session(HttpClient client) {
    }
}
