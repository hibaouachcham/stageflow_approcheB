package ma.stageflow.testing;

import ma.stageflow.domain.entreprise.Entreprise;
import ma.stageflow.domain.offer.Offre;
import ma.stageflow.domain.offer.StatutOffre;
import ma.stageflow.domain.user.User;
import ma.stageflow.domain.user.UserRole;
import ma.stageflow.persistence.repository.EntrepriseRepository;
import ma.stageflow.persistence.repository.OffreRepository;
import ma.stageflow.persistence.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** US-02 scenarios exercise real HTTP routes and compare persisted offer data. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class OfferFlowEndToEndTest {
    private static final Pattern CSRF_INPUT = Pattern.compile("name=\"_csrf\"[^>]*value=\"([^\"]+)\"");
    private static final String SECOND_TUTOR_CREDENTIAL = "test-" + UUID.randomUUID();

    @LocalServerPort
    private int port;

    @Value("${stageflow.demo.users.tuteur-alpha.password}")
    private String alphaPassword;

    @Value("${stageflow.demo.users.tuteur-beta.password}")
    private String betaPassword;

    @Value("${stageflow.demo.users.etudiant-info.password}")
    private String studentPassword;

    @Value("${stageflow.demo.users.responsable-info.password}")
    private String managerPassword;

    private final UserRepository users;
    private final EntrepriseRepository companies;
    private final OffreRepository offers;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    OfferFlowEndToEndTest(UserRepository users, EntrepriseRepository companies,
                          OffreRepository offers, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.companies = companies;
        this.offers = offers;
        this.passwordEncoder = passwordEncoder;
    }

    @BeforeEach
    void ensureSecondTutorInAlphaCompany() {
        if (users.findByLogin("tuteur-alpha-second").isEmpty()) {
            Entreprise alpha = companies.findById("ALPHA").orElseThrow();
            users.save(new User("tuteur-alpha-second", passwordEncoder.encode(SECOND_TUTOR_CREDENTIAL),
                    UserRole.TUTEUR, null, alpha));
        }
    }

    @Test
    void createEditSubmitAndRejectChangesAfterSubmission() throws Exception {
        Session owner = login("tuteur-alpha", alphaPassword);
        String originalTitle = unique("Stage US02");
        HttpResponse<String> created = post(owner, "/offres", validFields(originalTitle));
        assertTrue(isRedirect(created.statusCode()), "valid offer creation should redirect");
        assertTrue(get(owner, "/offres").body().contains(originalTitle));
        UUID offerId = offerForTitle(originalTitle).getId();

        Session colleague = login("tuteur-alpha-second", SECOND_TUTOR_CREDENTIAL);
        String modifiedTitle = unique("Offre modifiee");
        assertTrue(isRedirect(post(colleague, "/offres/" + offerId + "/modifier",
                validFields(modifiedTitle)).statusCode()));
        assertTrue(isRedirect(post(colleague, "/offres/" + offerId + "/soumettre", new String[0]).statusCode()));

        OfferSnapshot beforeRejectedWrites = snapshot(offers.findById(offerId).orElseThrow());
        HttpResponse<String> editSubmitted = post(owner, "/offres/" + offerId + "/modifier",
                validFields(unique("Tentative apres soumission")));
        HttpResponse<String> resubmit = post(owner, "/offres/" + offerId + "/soumettre", new String[0]);
        OfferSnapshot afterRejectedWrites = snapshot(offers.findById(offerId).orElseThrow());

        assertBusinessTransitionError(editSubmitted);
        assertBusinessTransitionError(resubmit);
        assertEquals(beforeRejectedWrites, afterRejectedWrites,
                "refused edit and resubmission must not change offer data");
    }

    @Test
    void creationValidatesAllSixRequiredFieldsInFrenchWithoutPersistence() throws Exception {
        Session tutor = login("tuteur-alpha", alphaPassword);
        long before = offers.count();
        String[] complete = validFields(unique("Offre valide"));

        for (int missingField = 0; missingField < complete.length; missingField += 2) {
            String[] invalid = new String[complete.length - 2];
            System.arraycopy(complete, 0, invalid, 0, missingField);
            System.arraycopy(complete, missingField + 2, invalid, missingField,
                    complete.length - missingField - 2);
            HttpResponse<String> response = post(tutor, "/offres", invalid);

            assertEquals(200, response.statusCode(), "missing " + complete[missingField] + " should redisplay form");
            String body = response.body().toLowerCase();
            assertTrue(body.contains("obligatoire") || body.contains("requis"),
                    "validation errors should be presented in French for " + complete[missingField]);
            assertEquals(before, offers.count(), "invalid input must not persist an offer");
        }
    }

    @Test
    void usersOutsideTutorRoleAndCompanyCannotCreateOrAccessOffers() throws Exception {
        Session alpha = login("tuteur-alpha", alphaPassword);
        String attemptedCrossCompanyTitle = unique("Tentative entreprise B");
        String[] fields = concat(validFields(attemptedCrossCompanyTitle), "entrepriseId", "BETA");
        HttpResponse<String> create = post(alpha, "/offres", fields);
        assertTrue(isRedirect(create.statusCode()));
        assertTrue(get(alpha, "/offres").body().contains(attemptedCrossCompanyTitle));
        Offre persisted = offerForTitle(attemptedCrossCompanyTitle);
        UUID offerId = persisted.getId();
        assertEquals("ALPHA", persisted.getEntreprise().getIdentifiant());

        Session beta = login("tuteur-beta", betaPassword);
        assertFalse(get(beta, "/offres").body().contains(attemptedCrossCompanyTitle),
                "client-supplied company must not move an offer to another company");
        OfferSnapshot beforeForeignActions = snapshot(offers.findById(offerId).orElseThrow());
        HttpResponse<String> foreignEdit = post(beta, "/offres/" + offerId + "/modifier",
                validFields(unique("Modification entreprise B")));
        HttpResponse<String> foreignSubmit = post(beta, "/offres/" + offerId + "/soumettre", new String[0]);
        OfferSnapshot afterForeignActions = snapshot(offers.findById(offerId).orElseThrow());
        assertTrue(isAccessRefusal(foreignEdit.statusCode()));
        assertTrue(isAccessRefusal(foreignSubmit.statusCode()));
        assertFalse(foreignEdit.body().contains(offerId.toString()));
        assertFalse(foreignSubmit.body().contains(offerId.toString()));
        assertEquals(beforeForeignActions, afterForeignActions,
                "foreign-company actions must not change offer data");

        Session student = login("etudiant-info", studentPassword);
        Session manager = login("responsable-info", managerPassword);
        assertTrue(isAccessRefusal(post(student, "/offres", validFields(unique("Etudiant"))).statusCode()));
        assertTrue(isAccessRefusal(post(manager, "/offres", validFields(unique("Responsable"))).statusCode()));

        Session anonymous = newSession();
        HttpResponse<String> anonymousResponse = post(anonymous, "/offres", validFields(unique("Anonyme")));
        assertTrue(isRedirect(anonymousResponse.statusCode()));
        assertTrue(redirectPath(anonymousResponse).startsWith("/login"));
    }

    private String[] validFields(String title) {
        return new String[]{"titre", title, "description", "Description de test", "filiereCiblee", "INFO",
                "dureeSemaines", "12", "lieu", "Rabat", "nombrePostes", "2"};
    }

    private String[] concat(String[] first, String... second) {
        String[] combined = new String[first.length + second.length];
        System.arraycopy(first, 0, combined, 0, first.length);
        System.arraycopy(second, 0, combined, first.length, second.length);
        return combined;
    }

    private Offre offerForTitle(String title) {
        return offers.findAll().stream().filter(offer -> title.equals(offer.getTitre()))
                .findFirst().orElseThrow(() -> new AssertionError("Offer was not persisted: " + title));
    }

    private OfferSnapshot snapshot(Offre offer) {
        return new OfferSnapshot(offer.getTitre(), offer.getDescription(),
                offer.getFiliereCiblee().getIdentifiant(), offer.getDureeSemaines(),
                offer.getLieu(), offer.getNombrePostes(), offer.getStatut(),
                offer.getHistoriqueStatuts().size());
    }

    private boolean isRedirect(int status) {
        return status >= 300 && status < 400;
    }

    private boolean isAccessRefusal(int status) {
        return status == 403 || status == 404;
    }

    private void assertBusinessTransitionError(HttpResponse<String> response) {
        assertTrue(response.statusCode() == 400 || response.statusCode() == 422,
                "a forbidden business transition must return a form error, not an access refusal");
        String body = response.body().toLowerCase();
        assertTrue(body.contains("soumise") || body.contains("brouillon") || body.contains("impossible"),
                "transition error must be explained in French");
    }

    private Session login(String username, String credential) throws Exception {
        Session session = newSession();
        HttpResponse<String> loginPage = send(session.client(), request("/login").GET().build());
        HttpResponse<String> response = send(session.client(), form("/login", csrfToken(loginPage.body()),
                "username", username, "password", credential));
        assertTrue(isRedirect(response.statusCode()), "login should redirect");
        return session;
    }

    private Session newSession() {
        CookieManager cookies = new CookieManager(null, CookiePolicy.ACCEPT_ALL);
        HttpClient client = HttpClient.newBuilder().cookieHandler(cookies)
                .followRedirects(HttpClient.Redirect.NEVER).build();
        return new Session(client);
    }

    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
    }

    private HttpResponse<String> get(Session session, String path) throws Exception {
        return send(session.client(), request(path).GET().build());
    }

    private HttpResponse<String> post(Session session, String path, String... fields) throws Exception {
        HttpResponse<String> page = get(session, "/login");
        return send(session.client(), form(path, csrfToken(page.body()), fields));
    }

    private HttpRequest form(String path, String csrf, String... fields) {
        StringBuilder body = new StringBuilder("_csrf=").append(encode(csrf));
        for (int index = 0; index < fields.length; index += 2) {
            body.append('&').append(encode(fields[index])).append('=').append(encode(fields[index + 1]));
        }
        return request(path).header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString())).build();
    }

    private HttpResponse<String> send(HttpClient client, HttpRequest request) throws Exception {
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private String csrfToken(String html) {
        Matcher matcher = CSRF_INPUT.matcher(html);
        assertTrue(matcher.find(), "page must expose a CSRF token");
        return matcher.group(1);
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private String redirectPath(HttpResponse<?> response) {
        URI location = URI.create(response.headers().firstValue("Location").orElseThrow());
        return location.getPath() + (location.getRawQuery() == null ? "" : "?" + location.getRawQuery());
    }

    private String unique(String prefix) {
        return prefix + " " + UUID.randomUUID();
    }

    private record Session(HttpClient client) {
    }

    private record OfferSnapshot(String title, String description, String programId, int duration,
                                 String location, int positions, StatutOffre status, int historyCount) {
    }
}
