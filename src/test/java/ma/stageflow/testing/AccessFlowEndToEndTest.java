package ma.stageflow.testing;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** HTTP-level end-to-end contract. Execution awaits the application scaffold. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(AccessTestConfiguration.class)
class AccessFlowEndToEndTest {
    private static final Pattern CSRF_INPUT = Pattern.compile(
            "name=\"_csrf\"[^>]*value=\"([^\"]+)\"");

    @LocalServerPort
    private int port;

    @Value("${stageflow.demo.users.etudiant-info.password}")
    private String studentInfoPassword;

    @Value("${stageflow.demo.users.tuteur-alpha.password}")
    private String tutorAlphaPassword;

    @Value("${stageflow.demo.users.responsable-info.password}")
    private String managerInfoPassword;

    @Test
    void validLoginUsesCsrfRedirectAndSessionCookie() throws Exception {
        Session session = newSession();
        HttpResponse<String> loginPage = send(session.client(), request("/login").GET().build());
        HttpResponse<String> response = send(session.client(), form("/login", csrfToken(loginPage.body()),
                "username", "etudiant-info", "password", studentInfoPassword));

        assertEquals(302, response.statusCode());
        assertEquals("/accueil", redirectPath(response));
        assertTrue(session.cookies().getCookieStore().getCookies().stream()
                .anyMatch(cookie -> cookie.getName().equals("JSESSIONID")));
        assertEquals(200, send(session.client(), request("/accueil").GET().build()).statusCode());

        Session withoutSessionCookie = newSession();
        HttpResponse<String> anonymousHome = send(withoutSessionCookie.client(),
                request("/accueil").GET().build());
        assertEquals(302, anonymousHome.statusCode());
        assertEquals("/login", redirectPath(anonymousHome));
    }

    @Test
    void invalidCredentialsAndMissingCsrfAreRejected() throws Exception {
        Session session = newSession();
        HttpResponse<String> loginPage = send(session.client(), request("/login").GET().build());

        HttpResponse<String> invalidLogin = send(session.client(), form("/login", csrfToken(loginPage.body()),
                "username", "etudiant-info", "password", "invalid-" + studentInfoPassword));
        assertEquals(302, invalidLogin.statusCode());
        assertEquals("/login?error", redirectPath(invalidLogin));

        HttpResponse<String> missingCsrf = send(session.client(),
                form("/login", null, "username", "etudiant-info", "password", studentInfoPassword));
        assertEquals(403, missingCsrf.statusCode());
    }

    @Test
    void anonymousAndOutOfScopeRequestsAreRefusedWithoutResourceDisclosure() throws Exception {
        Session anonymous = newSession();
        HttpResponse<String> anonymousResponse = send(anonymous.client(),
                request("/__test/access/tutor/offers/test-offre-alpha").GET().build());
        assertEquals(302, anonymousResponse.statusCode());
        assertEquals("/login", redirectPath(anonymousResponse));

        Session student = login("etudiant-info", studentInfoPassword);
        HttpResponse<String> ownApplication = send(student.client(),
                request("/__test/access/student/applications/test-candidature-info-owned").GET().build());
        HttpResponse<String> anotherStudentApplication = send(student.client(),
                request("/__test/access/student/applications/test-candidature-reseaux-owned").GET().build());

        Session tutor = login("tuteur-alpha", tutorAlphaPassword);
        HttpResponse<String> allowedOffer = send(tutor.client(),
                request("/__test/access/tutor/offers/test-offre-alpha").GET().build());
        HttpResponse<String> outsideOffer = send(tutor.client(),
                request("/__test/access/tutor/offers/test-offre-beta").GET().build());
        HttpResponse<String> allowedApplication = send(tutor.client(),
                request("/__test/access/tutor/applications/test-candidature-alpha").GET().build());
        HttpResponse<String> outsideApplication = send(tutor.client(),
                request("/__test/access/tutor/applications/test-candidature-beta").GET().build());

        Session manager = login("responsable-info", managerInfoPassword);
        HttpResponse<String> allowedManagerOffer = send(manager.client(),
                request("/__test/access/manager/offers/test-offre-info").GET().build());
        HttpResponse<String> outsideManagerOffer = send(manager.client(),
                request("/__test/access/manager/offers/test-offre-reseaux").GET().build());
        HttpResponse<String> missing = send(tutor.client(),
                request("/__test/access/tutor/offers/missing-offer").GET().build());

        assertEquals(204, ownApplication.statusCode());
        assertEquals(404, anotherStudentApplication.statusCode());
        assertEquals(204, allowedOffer.statusCode());
        assertEquals(404, outsideOffer.statusCode());
        assertEquals(204, allowedApplication.statusCode());
        assertEquals(404, outsideApplication.statusCode());
        assertEquals(204, allowedManagerOffer.statusCode());
        assertEquals(404, outsideManagerOffer.statusCode());
        assertEquals(404, missing.statusCode());
        assertFalse(outsideOffer.body().contains("test-offre-beta"));
        assertFalse(outsideApplication.body().contains("test-candidature-beta"));
        assertFalse(outsideManagerOffer.body().contains("test-offre-reseaux"));
        assertFalse(missing.body().contains("missing-offer"));
    }

    @Test
    void csrfProtectsPostAndLogoutInvalidatesTheSession() throws Exception {
        Session session = login("responsable-info", managerInfoPassword);
        HttpResponse<String> postLoginPage = send(session.client(), request("/login").GET().build());
        String csrf = csrfToken(postLoginPage.body());

        assertEquals(403, send(session.client(), form("/__test/csrf", null)).statusCode());
        assertEquals(204, send(session.client(), form("/__test/csrf", csrf)).statusCode());

        HttpResponse<String> logout = send(session.client(), form("/logout", csrf));
        assertEquals(302, logout.statusCode());
        assertEquals(302, send(session.client(), request("/accueil").GET().build()).statusCode());
    }

    private Session login(String username, String password) throws Exception {
        Session session = newSession();
        HttpResponse<String> loginPage = send(session.client(), request("/login").GET().build());
        String csrf = csrfToken(loginPage.body());
        send(session.client(), form("/login", csrf,
                "username", username, "password", password));
        return session;
    }

    private Session newSession() {
        CookieManager cookies = new CookieManager(null, CookiePolicy.ACCEPT_ALL);
        HttpClient client = HttpClient.newBuilder().cookieHandler(cookies)
                .followRedirects(HttpClient.Redirect.NEVER).build();
        return new Session(client, cookies);
    }

    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
    }

    private HttpRequest form(String path, String csrf, String... fields) {
        StringBuilder body = new StringBuilder();
        if (csrf != null) {
            body.append("_csrf=").append(encode(csrf));
        }
        for (int i = 0; i < fields.length; i += 2) {
            if (!body.isEmpty()) {
                body.append('&');
            }
            body.append(encode(fields[i])).append('=').append(encode(fields[i + 1]));
        }
        return request(path).header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString())).build();
    }

    private HttpResponse<String> send(HttpClient client, HttpRequest request) throws Exception {
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private String csrfToken(String html) {
        Matcher matcher = CSRF_INPUT.matcher(html);
        assertTrue(matcher.find(), "login page must expose a CSRF form token");
        return matcher.group(1);
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private String redirectPath(HttpResponse<?> response) {
        URI location = URI.create(response.headers().firstValue("Location").orElseThrow());
        return location.getPath() + (location.getRawQuery() == null ? "" : "?" + location.getRawQuery());
    }

    private record Session(HttpClient client, CookieManager cookies) {
    }
}
