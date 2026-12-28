package ma.stageflow.testing;

import ma.stageflow.application.command.OffreCommand;
import ma.stageflow.application.service.OffreService;
import ma.stageflow.domain.offer.Offre;
import ma.stageflow.domain.offer.StatutOffre;
import ma.stageflow.persistence.repository.OffreRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.test.context.ActiveProfiles;

import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** US-03 CA01 to CA05 coverage through the real Spring Security and HTTP routes. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class OffreExamenEndToEndTest {
    private static final Pattern CSRF_INPUT = Pattern.compile("name=\"_csrf\"[^>]*value=\"([^\"]+)\"");

    @LocalServerPort
    private int port;

    @Value("${stageflow.demo.users.tuteur-alpha.password}")
    private String tutorPassword;

    @Value("${stageflow.demo.users.responsable-info.password}")
    private String infoManagerPassword;

    @Value("${stageflow.demo.users.responsable-reseaux.password}")
    private String networksManagerPassword;

    private final OffreService tutorOffers;
    private final OffreRepository offers;

    @Autowired
    OffreExamenEndToEndTest(OffreService tutorOffers, OffreRepository offers) {
        this.tutorOffers = tutorOffers;
        this.offers = offers;
    }

    @Test
    void ca01ManagerListUsesPersistedProgramAndIgnoresClientProgramParameter() throws Exception {
        Offre infoSubmitted = submittedOffer("INFO");
        Offre networksSubmitted = submittedOffer("RESEAUX");
        Offre infoDraft = createOffer("INFO");
        Session manager = login("responsable-info", infoManagerPassword);

        HttpResponse<String> response = get(manager,
                "/responsable/offres?filiere=RESEAUX&filiereCiblee=RESEAUX");

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains(infoSubmitted.getTitre()));
        assertFalse(response.body().contains(networksSubmitted.getTitre()));
        assertFalse(response.body().contains(infoDraft.getTitre()));
    }

    @Test
    void ca03ManagerCanPublishSubmittedOfferThroughPostRoute() throws Exception {
        Offre submitted = submittedOffer("INFO");
        Session manager = login("responsable-info", infoManagerPassword);

        HttpResponse<String> response = post(manager,
                "/responsable/offres/" + submitted.getId() + "/publier");
        Offre persisted = reload(submitted.getId());

        assertTrue(isRedirect(response.statusCode()));
        assertEquals(StatutOffre.PUBLIEE, persisted.getStatut());
        assertEquals(StatutOffre.PUBLIEE, persisted.getHistoriqueStatuts().getLast().getNouveauStatut());
        assertEquals("responsable-info", persisted.getHistoriqueStatuts().getLast().getAuteur().getLogin());
    }

    @Test
    void ca02RefusalPostAcceptsExactlyOneThousandCharacters() throws Exception {
        Offre submitted = submittedOffer("INFO");
        Session manager = login("responsable-info", infoManagerPassword);
        String reason = "R".repeat(1000);

        HttpResponse<String> response = post(manager,
                "/responsable/offres/" + submitted.getId() + "/refuser", "motifRefus", reason);
        Offre persisted = reload(submitted.getId());

        assertTrue(isRedirect(response.statusCode()));
        assertEquals(StatutOffre.BROUILLON, persisted.getStatut());
        assertEquals(reason, persisted.getMotifRefus());
        assertEquals(reason, persisted.getHistoriqueStatuts().getLast().getMotifRefus());
    }

    @Test
    void ca02MissingMotifParameterBindsAsNullAndLeavesOfferUnchanged() throws Exception {
        assertInvalidRefusal(null, new String[0]);
    }

    @Test
    void ca02EmptyMotifIsRejectedWithoutChangingOfferOrHistory() throws Exception {
        assertInvalidRefusal("", new String[]{"motifRefus", ""});
    }

    @Test
    void ca02WhitespaceOnlyMotifIsRejectedWithoutChangingOfferOrHistory() throws Exception {
        assertInvalidRefusal(" \t  ", new String[]{"motifRefus", " \t  "});
    }

    @Test
    void ca02OneThousandAndOneCharacterMotifIsRejectedWithoutChangingOfferOrHistory() throws Exception {
        assertInvalidRefusal("R".repeat(1001), new String[]{"motifRefus", "R".repeat(1001)});
    }

    @Test
    void ca04ForeignManagerCannotPublishAndResponseDoesNotDiscloseOffer() throws Exception {
        Offre submitted = submittedOffer("INFO");
        Session foreignManager = login("responsable-reseaux", networksManagerPassword);

        assertForeignActionRejected(submitted, foreignManager,
                "/responsable/offres/" + submitted.getId() + "/publier", new String[0]);
    }

    @Test
    void ca04ForeignManagerCannotRefuseAndResponseDoesNotDiscloseOffer() throws Exception {
        Offre submitted = submittedOffer("INFO");
        Session foreignManager = login("responsable-reseaux", networksManagerPassword);

        assertForeignActionRejected(submitted, foreignManager,
                "/responsable/offres/" + submitted.getId() + "/refuser",
                new String[]{"motifRefus", "Tentative non autorisée."});
    }

    @Test
    void ca05TutorSeesCurrentReasonAndResubmissionKeepsEachHistoricalReason() throws Exception {
        Offre submitted = createOffer("INFO");
        Session tutor = login("tuteur-alpha", tutorPassword);
        HttpResponse<String> firstSubmission = post(tutor,
                "/offres/" + submitted.getId() + "/soumettre");
        assertTrue(isRedirect(firstSubmission.statusCode()));
        assertEquals(StatutOffre.SOUMISE, reload(submitted.getId()).getStatut());

        Session manager = login("responsable-info", infoManagerPassword);
        String firstReason = "Première correction demandée.";
        String secondReason = "Deuxième correction demandée.";

        assertTrue(isRedirect(post(manager, "/responsable/offres/" + submitted.getId() + "/refuser",
                "motifRefus", firstReason).statusCode()));
        assertTrue(get(tutor, "/offres").body().contains(firstReason));

        String[] editFields = offerFields("Offre corrigée " + UUID.randomUUID(), "INFO");
        assertTrue(isRedirect(post(tutor, "/offres/" + submitted.getId() + "/modifier", editFields).statusCode()));
        assertTrue(isRedirect(post(tutor, "/offres/" + submitted.getId() + "/soumettre").statusCode()));
        Offre resubmitted = reload(submitted.getId());
        assertEquals(StatutOffre.SOUMISE, resubmitted.getStatut());
        assertNull(resubmitted.getMotifRefus());
        assertTrue(resubmitted.getHistoriqueStatuts().stream()
                .anyMatch(history -> firstReason.equals(history.getMotifRefus())));

        assertTrue(isRedirect(post(manager, "/responsable/offres/" + submitted.getId() + "/refuser",
                "motifRefus", secondReason).statusCode()));
        Offre refusedAgain = reload(submitted.getId());
        String tutorList = get(tutor, "/offres").body();

        assertEquals(StatutOffre.BROUILLON, refusedAgain.getStatut());
        assertEquals(secondReason, refusedAgain.getMotifRefus());
        assertTrue(tutorList.contains(secondReason));
        assertEquals(2, refusedAgain.getHistoriqueStatuts().stream()
                .filter(history -> history.getMotifRefus() != null).count());
        assertTrue(refusedAgain.getHistoriqueStatuts().stream()
                .anyMatch(history -> firstReason.equals(history.getMotifRefus())));
        assertTrue(refusedAgain.getHistoriqueStatuts().stream()
                .anyMatch(history -> secondReason.equals(history.getMotifRefus())));
    }

    private void assertInvalidRefusal(String reason, String[] fields) throws Exception {
        Offre submitted = submittedOffer("INFO");
        Session manager = login("responsable-info", infoManagerPassword);
        OfferSnapshot before = snapshot(reload(submitted.getId()));

        HttpResponse<String> response = post(manager,
                "/responsable/offres/" + submitted.getId() + "/refuser", fields);

        assertEquals(200, response.statusCode());
        assertTrue(response.body().toLowerCase().contains("motif"));
        if (reason != null && reason.length() > 1000) {
            assertTrue(response.body().contains("1000"));
        }
        assertEquals(before, snapshot(reload(submitted.getId())));
    }

    private void assertForeignActionRejected(Offre submitted, Session manager,
                                             String path, String[] fields) throws Exception {
        OfferSnapshot before = snapshot(reload(submitted.getId()));

        HttpResponse<String> response = post(manager, path, fields);

        assertTrue(response.statusCode() == 403 || response.statusCode() == 404);
        assertFalse(response.body().contains(submitted.getId().toString()));
        assertFalse(response.body().contains(submitted.getTitre()));
        assertFalse(response.body().contains(submitted.getDescription()));
        assertEquals(before, snapshot(reload(submitted.getId())));
    }

    private Offre submittedOffer(String programId) {
        Offre offer = createOffer(programId);
        tutorOffers.soumettreBrouillon(actor("tuteur-alpha", "ROLE_TUTEUR"), offer.getId());
        return reload(offer.getId());
    }

    private Offre createOffer(String programId) {
        String title = "Offre US03 E2E " + UUID.randomUUID();
        return tutorOffers.creerOffre(actor("tuteur-alpha", "ROLE_TUTEUR"),
                new OffreCommand(title, "Description E2E " + UUID.randomUUID(),
                        programId, 12, "Rabat", 2));
    }

    private Offre reload(UUID id) {
        return offers.findById(id).orElseThrow();
    }

    private OfferSnapshot snapshot(Offre offer) {
        return new OfferSnapshot(offer.getTitre(), offer.getDescription(), offer.getStatut(),
                offer.getMotifRefus(), offer.getHistoriqueStatuts().stream()
                        .map(history -> new HistorySnapshot(history.getAuteur().getLogin(),
                                history.getDateHeure(), history.getAncienStatut(),
                                history.getNouveauStatut(), history.getMotifRefus()))
                        .toList());
    }

    private String[] offerFields(String title, String programId) {
        return new String[]{"titre", title, "description", "Description corrigée", "filiereCiblee", programId,
                "dureeSemaines", "12", "lieu", "Rabat", "nombrePostes", "2"};
    }

    private Authentication actor(String login, String role) {
        return org.springframework.security.authentication.UsernamePasswordAuthenticationToken.authenticated(
                login, "not-used", List.<GrantedAuthority>of(() -> role));
    }

    private Session login(String username, String password) throws Exception {
        Session session = newSession();
        HttpResponse<String> loginPage = get(session, "/login");
        HttpResponse<String> response = postWithToken(session, "/login", csrfToken(loginPage.body()),
                "username", username, "password", password);
        assertTrue(isRedirect(response.statusCode()), "login should redirect");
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

    private HttpResponse<String> post(Session session, String path, String... fields) throws Exception {
        HttpResponse<String> loginPage = get(session, "/login");
        return postWithToken(session, path, csrfToken(loginPage.body()), fields);
    }

    private HttpResponse<String> postWithToken(Session session, String path, String csrf,
                                               String... fields) throws Exception {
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
        assertTrue(matcher.find(), "page must expose a CSRF token");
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

    private record HistorySnapshot(String author, Instant at, StatutOffre oldStatus,
                                   StatutOffre newStatus, String reason) {
    }

    private record OfferSnapshot(String title, String description, StatutOffre status,
                                 String currentReason, List<HistorySnapshot> history) {
    }
}
