package ma.stageflow.testing;

import ma.stageflow.domain.offer.Offre;
import ma.stageflow.domain.offer.StatutOffre;
import ma.stageflow.persistence.repository.OffreRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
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
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Length limits are verified on production routes and must not partially persist. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class OfferLengthValidationEndToEndTest {
    private static final Pattern CSRF_INPUT = Pattern.compile("name=\"_csrf\"[^>]*value=\"([^\"]+)\"");

    @LocalServerPort
    private int port;

    @Value("${stageflow.demo.users.tuteur-alpha.password}")
    private String tutorCredential;

    @Autowired
    private OffreRepository offers;

    @Test
    void creationRejectsOverlongTitleDescriptionAndLocationWithoutPersistence() throws Exception {
        Session tutor = login();
        long before = offers.count();
        List<InvalidInput> invalidInputs = List.of(
                new InvalidInput("titre", "T".repeat(161), "160"),
                new InvalidInput("description", "D".repeat(4001), "4000"),
                new InvalidInput("lieu", "L".repeat(161), "160"));

        for (InvalidInput invalid : invalidInputs) {
            HttpResponse<String> response = post(tutor, "/offres", fields(invalid));

            assertEquals(200, response.statusCode(), "invalid " + invalid.field() + " should redisplay the form");
            assertFrenchLengthError(response, invalid.maximum());
            assertEquals(before, offers.count(), "invalid " + invalid.field() + " must not persist an offer");
        }
    }

    @Test
    void modificationRejectsOverlongTitleDescriptionAndLocationWithoutChangingDraft() throws Exception {
        Session tutor = login();
        String uniqueTitle = "Offre avant limites " + UUID.randomUUID();
        HttpResponse<String> created = post(tutor, "/offres", validFields(uniqueTitle));
        assertEquals(302, created.statusCode());
        Offre offer = findByTitle(uniqueTitle);
        OfferSnapshot before = snapshot(offers.findById(offer.getId()).orElseThrow());
        List<InvalidInput> invalidInputs = List.of(
                new InvalidInput("titre", "T".repeat(161), "160"),
                new InvalidInput("description", "D".repeat(4001), "4000"),
                new InvalidInput("lieu", "L".repeat(161), "160"));

        for (InvalidInput invalid : invalidInputs) {
            HttpResponse<String> response = post(tutor, "/offres/" + offer.getId() + "/modifier",
                    fields(invalid));

            assertEquals(200, response.statusCode(), "invalid " + invalid.field() + " should redisplay the form");
            assertFrenchLengthError(response, invalid.maximum());
            assertEquals(before, snapshot(offers.findById(offer.getId()).orElseThrow()),
                    "invalid " + invalid.field() + " must leave the draft unchanged");
        }
    }

    private void assertFrenchLengthError(HttpResponse<String> response, String maximum) {
        String body = response.body().toLowerCase();
        assertTrue(body.contains("ne peut pas dépasser") && body.contains(maximum),
                "form must show the French maximum-length message");
    }

    private Offre findByTitle(String title) {
        return offers.findAll().stream().filter(offer -> title.equals(offer.getTitre()))
                .findFirst().orElseThrow(() -> new AssertionError("Offer was not persisted: " + title));
    }

    private OfferSnapshot snapshot(Offre offer) {
        return new OfferSnapshot(offer.getTitre(), offer.getDescription(),
                offer.getFiliereCiblee().getIdentifiant(), offer.getDureeSemaines(),
                offer.getLieu(), offer.getNombrePostes(), offer.getStatut(),
                offer.getHistoriqueStatuts().size());
    }

    private String[] fields(InvalidInput invalid) {
        String[] fields = validFields("Offre de validation " + UUID.randomUUID());
        for (int index = 0; index < fields.length; index += 2) {
            if (fields[index].equals(invalid.field())) {
                fields[index + 1] = invalid.value();
                break;
            }
        }
        return fields;
    }

    private String[] validFields(String title) {
        return new String[]{"titre", title, "description", "Description de test", "filiereCiblee", "INFO",
                "dureeSemaines", "12", "lieu", "Rabat", "nombrePostes", "2"};
    }

    private Session login() throws Exception {
        Session session = newSession();
        HttpResponse<String> loginPage = get(session, "/login");
        HttpResponse<String> response = postWithToken(session, "/login", csrfToken(loginPage.body()),
                "username", "tuteur-alpha", "password", tutorCredential);
        assertEquals(302, response.statusCode());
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
        HttpResponse<String> page = get(session, "/login");
        return postWithToken(session, path, csrfToken(page.body()), fields);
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

    private record Session(HttpClient client) {
    }

    private record InvalidInput(String field, String value, String maximum) {
    }

    private record OfferSnapshot(String title, String description, String programId, int duration,
                                 String location, int positions, StatutOffre status, int historyCount) {
    }
}
