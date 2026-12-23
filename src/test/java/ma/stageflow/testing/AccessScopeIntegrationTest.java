package ma.stageflow.testing;

import ma.stageflow.application.service.AccessScopeService;
import ma.stageflow.domain.user.User;
import ma.stageflow.persistence.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Integration contract: resource associations are resolved from the test database. */
@SpringBootTest
@ActiveProfiles("test")
@Import(AccessTestConfiguration.class)
class AccessScopeIntegrationTest {
    @Autowired
    private AccessScopeService accessScopeService;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${stageflow.demo.users.etudiant-info.password}")
    private String studentInfoPassword;

    @Value("${stageflow.demo.users.etudiant-reseaux.password}")
    private String studentNetworksPassword;

    @Value("${stageflow.demo.users.responsable-info.password}")
    private String managerInfoPassword;

    @Value("${stageflow.demo.users.responsable-reseaux.password}")
    private String managerNetworksPassword;

    @Value("${stageflow.demo.users.tuteur-alpha.password}")
    private String tutorAlphaPassword;

    @Value("${stageflow.demo.users.tuteur-beta.password}")
    private String tutorBetaPassword;

    @Test
    void demonstrationAccountsCoverRolesProgramsAndCompaniesWithoutPlaintextPasswords() {
        assertAccount("etudiant-info", "ROLE_ETUDIANT", studentInfoPassword, "INFO", null);
        assertAccount("etudiant-reseaux", "ROLE_ETUDIANT", studentNetworksPassword, "RESEAUX", null);
        assertAccount("responsable-info", "ROLE_RESPONSABLE", managerInfoPassword, "INFO", null);
        assertAccount("responsable-reseaux", "ROLE_RESPONSABLE", managerNetworksPassword, "RESEAUX", null);
        assertAccount("tuteur-alpha", "ROLE_TUTEUR", tutorAlphaPassword, null, "ALPHA");
        assertAccount("tuteur-beta", "ROLE_TUTEUR", tutorBetaPassword, null, "BETA");
    }

    @Test
    void studentScopeUsesPersistedApplicationOwner() {
        Authentication student = actor("etudiant-info", "ROLE_ETUDIANT");

        assertDoesNotThrow(() -> accessScopeService.requireStudentApplication(
                student, "test-candidature-info-owned"));
        assertThrows(AccessDeniedException.class, () -> accessScopeService.requireStudentApplication(
                student, "test-candidature-reseaux-owned"));
    }

    @Test
    void tutorScopeUsesPersistedOfferCompanyForOffersAndApplications() {
        Authentication tutor = actor("tuteur-alpha", "ROLE_TUTEUR");

        assertDoesNotThrow(() -> accessScopeService.requireTutorOffer(tutor, "test-offre-alpha"));
        assertThrows(AccessDeniedException.class,
                () -> accessScopeService.requireTutorOffer(tutor, "test-offre-beta"));
        assertDoesNotThrow(() -> accessScopeService.requireTutorApplication(
                tutor, "test-candidature-alpha"));
        assertThrows(AccessDeniedException.class, () -> accessScopeService.requireTutorApplication(
                tutor, "test-candidature-beta"));
    }

    @Test
    void managerScopeUsesPersistedOfferProgram() {
        Authentication manager = actor("responsable-info", "ROLE_RESPONSABLE");

        assertDoesNotThrow(() -> accessScopeService.requireManagerOffer(manager, "test-offre-info"));
        assertThrows(AccessDeniedException.class,
                () -> accessScopeService.requireManagerOffer(manager, "test-offre-reseaux"));
    }

    @Test
    void nonexistentAndOutOfScopeResourcesAreDenied() {
        Authentication tutor = actor("tuteur-alpha", "ROLE_TUTEUR");

        assertThrows(AccessDeniedException.class,
                () -> accessScopeService.requireTutorOffer(tutor, "missing-offer"));
        assertThrows(AccessDeniedException.class,
                () -> accessScopeService.requireTutorOffer(tutor, "test-offre-beta"));
    }

    private Authentication actor(String login, String role) {
        return UsernamePasswordAuthenticationToken.authenticated(login, "not-used",
                java.util.List.of(() -> role));
    }

    private void assertAccount(String login, String expectedRole, String rawTestPassword,
                               String expectedProgram, String expectedCompany) {
        UserDetails account = userDetailsService.loadUserByUsername(login);
        User persistedUser = userRepository.findByLogin(login).orElseThrow();

        org.junit.jupiter.api.Assertions.assertTrue(account.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals(expectedRole)));
        org.junit.jupiter.api.Assertions.assertNotEquals(rawTestPassword, account.getPassword());
        org.junit.jupiter.api.Assertions.assertTrue(passwordEncoder.matches(
                rawTestPassword, account.getPassword()));
        org.junit.jupiter.api.Assertions.assertEquals(expectedProgram,
                persistedUser.getFiliere() == null ? null : persistedUser.getFiliere().getIdentifiant());
        org.junit.jupiter.api.Assertions.assertEquals(expectedCompany,
                persistedUser.getEntreprise() == null ? null : persistedUser.getEntreprise().getIdentifiant());
    }
}
