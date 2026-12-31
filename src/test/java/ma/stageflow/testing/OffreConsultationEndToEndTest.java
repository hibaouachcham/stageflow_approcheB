package ma.stageflow.testing;

import ma.stageflow.application.command.OffreCommand;
import ma.stageflow.application.service.OffreExamenService;
import ma.stageflow.application.service.OffreService;
import ma.stageflow.domain.offer.Offre;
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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Real HTTP and Spring Security coverage for US-04 CA01 to CA04. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class OffreConsultationEndToEndTest {
    private static final Pattern CSRF_INPUT = Pattern.compile("name=\"_csrf\"[^>]*value=\"([^\"]+)\"");

    @LocalServerPort
    private int port;

    @Value("${stageflow.demo.users.etudiant-info.password}")
    private String infoStudentPassword;

    @Value("${stageflow.demo.users.etudiant-reseaux.password}")
    private String networksStudentPassword;

    @Value("${stageflow.demo.users.tuteur-alpha.password}")
    private String tutorPassword;

    private final OffreService tutorOffers;
    private final OffreExamenService managerOffers;
    private final OffreRepository offers;

    @Autowired
    OffreConsultationEndToEndTest(OffreService tutorOffers, OffreExamenService managerOffers,
                                  OffreRepository offers) {
        this.tutorOffers = tutorOffers;
        this.managerOffers = managerOffers;
        this.offers = offers;
    }

    @Test
    void ca01AndCa04StudentSeesOnlyPublishedOffersForOwnProgramEvenWithForeignProgramParameter()
            throws Exception {
        String marker = unique("US04 scope");
        Offre infoPublished = createAndPublish("INFO", marker + " INFO publiée", "Description", "Rabat");
        Offre networksPublished = createAndPublish("RESEAUX", marker + " RESEAUX publiée", "Description", "Rabat");
        Offre infoDraft = createOffer("INFO", marker + " INFO brouillon", "Description", "Rabat");
        Session student = login("etudiant-info", infoStudentPassword);

        HttpResponse<String> response = get(student,
                "/etudiant/offres?filiere=RESEAUX&filiereCiblee=RESEAUX");
        String body = response.body();

        assertEquals(200, response.statusCode());
        assertTrue(body.contains(infoPublished.getTitre()));
        assertFalse(body.contains(networksPublished.getTitre()));
        assertFalse(body.contains(infoDraft.getTitre()));
    }

    @Test
    void ca02KeywordFindsTitleOrDescriptionCaseInsensitivelyBySubstring() throws Exception {
        String keyword = "US04Keyword" + UUID.randomUUID().toString().replace("-", "");
        Offre titleOnly = createAndPublish("INFO", "Titre " + keyword, "Description neutre", "Rabat");
        Offre descriptionOnly = createAndPublish("INFO", "Titre neutre", "Texte " + keyword, "Casa");
        Offre noMatch = createAndPublish("INFO", "Titre sans correspondance", "Description neutre", "Fes");
        Session student = login("etudiant-info", infoStudentPassword);

        HttpResponse<String> response = get(student,
                "/etudiant/offres?motCle=" + encode(keyword.toLowerCase()));

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains(titleOnly.getTitre()));
        assertTrue(response.body().contains(descriptionOnly.getTitre()));
        assertFalse(response.body().contains(noMatch.getTitre()));
    }

    @Test
    void ca02NoMatchingKeywordShowsEmptyState() throws Exception {
        String keyword = unique("US04NoMatchSearch");
        Offre published = createAndPublish("INFO", "Offre de stage sans terme recherché",
                "Description sans le terme attendu", "Rabat");
        Session student = login("etudiant-info", infoStudentPassword);

        HttpResponse<String> response = get(student, "/etudiant/offres?motCle=" + encode(keyword));

        assertEquals(200, response.statusCode());
        assertFalse(response.body().contains(published.getTitre()));
        assertTrue(response.body().contains("Aucune offre publiée ne correspond à votre recherche."));
    }

    @Test
    void ca03LocationFilterMatchesSubstringAndCombinesWithKeyword() throws Exception {
        String keyword = "US04Place" + UUID.randomUUID().toString().replace("-", "");
        Offre matching = createAndPublish("INFO", "Titre correspondant " + keyword,
                "Description", "Casablanca centre");
        Offre otherLocation = createAndPublish("INFO", "Titre autre lieu " + keyword,
                "Description", "Rabat centre");
        Offre otherKeyword = createAndPublish("INFO", "Titre autre mot-clé " + UUID.randomUUID(),
                "Description", "Casablanca nord");
        Session student = login("etudiant-info", infoStudentPassword);

        HttpResponse<String> response = get(student, "/etudiant/offres?motCle=" + encode(keyword.toLowerCase())
                + "&lieu=CASA");

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains(matching.getTitre()));
        assertFalse(response.body().contains(otherLocation.getTitre()));
        assertFalse(response.body().contains(otherKeyword.getTitre()));
    }

    @Test
    void ca03LocationOnlyFilterReturnsMatchingPublishedOffersOnly() throws Exception {
        String marker = unique("US04LieuSeul");
        Offre matching = createAndPublish("INFO", marker + " lieu correspondant",
                "Description", "Casablanca centre");
        Offre otherLocation = createAndPublish("INFO", marker + " autre lieu",
                "Description", "Rabat centre");
        Offre otherProgram = createAndPublish("RESEAUX", marker + " autre filière",
                "Description", "Casablanca centre");
        Offre unpublished = createOffer("INFO", marker + " non publiée",
                "Description", "Casablanca centre");
        Session student = login("etudiant-info", infoStudentPassword);

        HttpResponse<String> response = get(student, "/etudiant/offres?lieu=" + encode("CASA"));

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains(matching.getTitre()));
        assertFalse(response.body().contains(otherLocation.getTitre()));
        assertFalse(response.body().contains(otherProgram.getTitre()));
        assertFalse(response.body().contains(unpublished.getTitre()));
    }

    @Test
    void ca04AnonymousAndNonStudentCannotOpenStudentPage() throws Exception {
        Session anonymous = newSession();
        HttpResponse<String> anonymousResponse = get(anonymous, "/etudiant/offres");
        assertTrue(isRedirect(anonymousResponse.statusCode()));
        assertTrue(redirectPath(anonymousResponse).startsWith("/login"));

        Session tutor = login("tuteur-alpha", tutorPassword);
        HttpResponse<String> tutorResponse = get(tutor, "/etudiant/offres");
        assertTrue(tutorResponse.statusCode() == 403 || tutorResponse.statusCode() == 404);

        Session otherProgramStudent = login("etudiant-reseaux", networksStudentPassword);
        HttpResponse<String> studentResponse = get(otherProgramStudent, "/etudiant/offres");
        assertEquals(200, studentResponse.statusCode());
    }

    private Offre createAndPublish(String programId, String title, String description, String location) {
        Offre offer = createOffer(programId, title, description, location);
        tutorOffers.soumettreBrouillon(actor("tuteur-alpha", "ROLE_TUTEUR"), offer.getId());
        String manager = "INFO".equals(programId) ? "responsable-info" : "responsable-reseaux";
        managerOffers.publier(actor(manager, "ROLE_RESPONSABLE"), offer.getId());
        return offers.findById(offer.getId()).orElseThrow();
    }

    private Offre createOffer(String programId, String title, String description, String location) {
        return tutorOffers.creerOffre(actor("tuteur-alpha", "ROLE_TUTEUR"),
                new OffreCommand(title, description, programId, 12, location, 1));
    }

    private org.springframework.security.core.Authentication actor(String login, String role) {
        return org.springframework.security.authentication.UsernamePasswordAuthenticationToken.authenticated(
                login, "unused", List.of(() -> role));
    }

    private Session login(String username, String password) throws Exception {
        Session session = newSession();
        HttpResponse<String> loginPage = get(session, "/login");
        HttpResponse<String> response = post(session, "/login", csrfToken(loginPage.body()),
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
        assertTrue(matcher.find(), "login page must expose a CSRF token");
        return matcher.group(1);
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private String redirectPath(HttpResponse<?> response) {
        URI location = URI.create(response.headers().firstValue("Location").orElseThrow());
        return location.getPath() + (location.getRawQuery() == null ? "" : "?" + location.getRawQuery());
    }

    private boolean isRedirect(int status) {
        return status >= 300 && status < 400;
    }

    private String unique(String prefix) {
        return prefix + " " + UUID.randomUUID();
    }

    private record Session(HttpClient client) {
    }
}
