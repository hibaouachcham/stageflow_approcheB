package ma.stageflow.application.service;

import ma.stageflow.application.port.CandidatureTraitementRepository;
import ma.stageflow.domain.candidature.Candidature;
import ma.stageflow.domain.candidature.StatutCandidature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CandidatureTraitementServiceTest {
    private final CandidatureTraitementRepository repository = mock(CandidatureTraitementRepository.class);
    private final AccessScopeService accessScope = mock(AccessScopeService.class);
    private final CandidatureTraitementService service = new CandidatureTraitementService(repository, accessScope);
    private final UUID applicationId = UUID.randomUUID();
    private final Authentication tutor = UsernamePasswordAuthenticationToken.authenticated(
            "tuteur-alpha", "unused", List.of(() -> "ROLE_TUTEUR"));

    @BeforeEach
    void allowTutorScope() {
        Candidature application = mock(Candidature.class);
        when(repository.findById(applicationId)).thenReturn(Optional.of(application));
    }

    @Test
    void acceptsOnlyTheThreeSpecifiedTransitionsAndPersistsTheActor() {
        Candidature submitted = application(StatutCandidature.SOUMISE);
        Candidature inReview = application(StatutCandidature.EN_ETUDE);
        when(repository.findById(applicationId)).thenReturn(Optional.of(submitted), Optional.of(inReview));

        service.traiter(tutor, applicationId, StatutCandidature.EN_ETUDE);
        service.traiter(tutor, applicationId, StatutCandidature.RETENUE);

        verify(accessScope, org.mockito.Mockito.times(2)).requireTutorApplication(tutor, applicationId.toString());
        verify(repository).transitioner(applicationId, "tuteur-alpha", StatutCandidature.EN_ETUDE);
        verify(repository).transitioner(applicationId, "tuteur-alpha", StatutCandidature.RETENUE);
    }

    @Test
    void rejectsInvalidTransitionWithoutPersisting() {
        Candidature submitted = application(StatutCandidature.SOUMISE);
        when(repository.findById(applicationId)).thenReturn(Optional.of(submitted));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> service.traiter(tutor, applicationId, StatutCandidature.RETENUE));

        assertEquals("Transition de candidature interdite.", exception.getMessage());
        verify(repository, never()).transitioner(any(), any(), any());
    }

    @Test
    void rejectsEveryOtherTransitionFromSubmittedReviewTerminalAndWithdrawnStates() {
        Map<StatutCandidature, List<StatutCandidature>> invalidTargets = Map.of(
                StatutCandidature.SOUMISE, List.of(StatutCandidature.SOUMISE, StatutCandidature.RETENUE,
                        StatutCandidature.REFUSEE, StatutCandidature.RETIREE),
                StatutCandidature.EN_ETUDE, List.of(StatutCandidature.SOUMISE, StatutCandidature.EN_ETUDE,
                        StatutCandidature.RETIREE),
                StatutCandidature.RETENUE, List.of(StatutCandidature.SOUMISE, StatutCandidature.EN_ETUDE,
                        StatutCandidature.RETENUE, StatutCandidature.REFUSEE, StatutCandidature.RETIREE),
                StatutCandidature.REFUSEE, List.of(StatutCandidature.SOUMISE, StatutCandidature.EN_ETUDE,
                        StatutCandidature.RETENUE, StatutCandidature.REFUSEE, StatutCandidature.RETIREE),
                StatutCandidature.RETIREE, List.of(StatutCandidature.SOUMISE, StatutCandidature.EN_ETUDE,
                        StatutCandidature.RETENUE, StatutCandidature.REFUSEE, StatutCandidature.RETIREE));

        invalidTargets.forEach((current, targets) -> targets.forEach(target -> {
            Candidature application = application(current);
            when(repository.findById(applicationId)).thenReturn(Optional.of(application));

            assertThrows(IllegalArgumentException.class, () -> service.traiter(tutor, applicationId, target),
                    current + " vers " + target + " doit être refusé");
        }));

        verify(repository, never()).transitioner(any(), any(), any());
    }

    @Test
    void rejectsMissingApplicationAndDoesNotWriteHistory() {
        UUID missing = UUID.randomUUID();
        when(repository.findById(missing)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> service.traiter(tutor, missing, StatutCandidature.EN_ETUDE));

        verify(repository, never()).transitioner(any(), any(), any());
    }

    @Test
    void rejectsAnonymousAndOutOfScopeTutorsBeforePersistence() {
        Authentication anonymous = UsernamePasswordAuthenticationToken.unauthenticated("anonymous", "");
        org.mockito.Mockito.doThrow(new AccessDeniedException("Accès refusé."))
                .when(accessScope).requireTutorApplication(anonymous, applicationId.toString());

        assertThrows(AccessDeniedException.class,
                () -> service.traiter(anonymous, applicationId, StatutCandidature.EN_ETUDE));

        verify(repository, never()).transitioner(any(), any(), any());
    }

    private Candidature application(StatutCandidature status) {
        Candidature application = mock(Candidature.class);
        when(application.getStatut()).thenReturn(status);
        return application;
    }
}
