package ma.stageflow.application.service;

import ma.stageflow.application.port.AccessScopeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Contract tests for server-resolved resource ownership. */
class AccessScopeServiceTest {
    private AccessScopeRepository scopes;
    private AccessScopeService service;

    @BeforeEach
    void setUp() {
        scopes = mock(AccessScopeRepository.class);
        service = new AccessScopeService(scopes);
    }

    @Test
    void studentCanAccessOnlyTheirApplication() {
        Authentication actor = actor("etudiant-info", "ROLE_ETUDIANT");
        when(scopes.isApplicationOwnedByStudent("candidature-info", "etudiant-info"))
                .thenReturn(true);
        when(scopes.isApplicationOwnedByStudent("candidature-other", "etudiant-info"))
                .thenReturn(false);

        assertDoesNotThrow(() -> service.requireStudentApplication(actor, "candidature-info"));
        assertThrows(AccessDeniedException.class,
                () -> service.requireStudentApplication(actor, "candidature-other"));
    }

    @Test
    void tutorCanAccessOnlyResourcesBelongingToTheirCompany() {
        Authentication actor = actor("tuteur-alpha", "ROLE_TUTEUR");
        when(scopes.isOfferOwnedByTutorCompany("offre-alpha", "tuteur-alpha"))
                .thenReturn(true);
        when(scopes.isOfferOwnedByTutorCompany("offre-beta", "tuteur-alpha"))
                .thenReturn(false);
        when(scopes.isApplicationForTutorCompany("candidature-alpha", "tuteur-alpha"))
                .thenReturn(true);
        when(scopes.isApplicationForTutorCompany("candidature-beta", "tuteur-alpha"))
                .thenReturn(false);

        assertDoesNotThrow(() -> service.requireTutorOffer(actor, "offre-alpha"));
        assertThrows(AccessDeniedException.class,
                () -> service.requireTutorOffer(actor, "offre-beta"));
        assertDoesNotThrow(() -> service.requireTutorApplication(actor, "candidature-alpha"));
        assertThrows(AccessDeniedException.class,
                () -> service.requireTutorApplication(actor, "candidature-beta"));
    }

    @Test
    void managerCanAccessOnlyOffersTargetingTheirProgram() {
        Authentication actor = actor("responsable-info", "ROLE_RESPONSABLE");
        when(scopes.isOfferTargetedToManagerProgram("offre-info", "responsable-info"))
                .thenReturn(true);
        when(scopes.isOfferTargetedToManagerProgram("offre-reseaux", "responsable-info"))
                .thenReturn(false);

        assertDoesNotThrow(() -> service.requireManagerOffer(actor, "offre-info"));
        assertThrows(AccessDeniedException.class,
                () -> service.requireManagerOffer(actor, "offre-reseaux"));
    }

    @Test
    void roleMismatchIsDeniedEvenWhenRepositoryWouldAllowResource() {
        Authentication actor = actor("etudiant-info", "ROLE_ETUDIANT");
        when(scopes.isOfferOwnedByTutorCompany("offre-alpha", "etudiant-info"))
                .thenReturn(true);

        assertThrows(AccessDeniedException.class,
                () -> service.requireTutorOffer(actor, "offre-alpha"));
    }

    @Test
    void nullAuthenticationIsDeniedWithoutCallingRepositoryPort() {
        assertThrows(AccessDeniedException.class,
                () -> service.requireStudentApplication(null, "candidature-info"));

        verifyNoInteractions(scopes);
    }

    @Test
    void unauthenticatedAuthenticationIsDeniedWithoutCallingRepositoryPort() {
        Authentication actor = UsernamePasswordAuthenticationToken.unauthenticated(
                "etudiant-info", "not-used");

        assertThrows(AccessDeniedException.class,
                () -> service.requireStudentApplication(actor, "candidature-info"));

        verifyNoInteractions(scopes);
    }

    private Authentication actor(String login, String role) {
        return UsernamePasswordAuthenticationToken.authenticated(login, "not-used", 
                java.util.List.of(() -> role));
    }
}
