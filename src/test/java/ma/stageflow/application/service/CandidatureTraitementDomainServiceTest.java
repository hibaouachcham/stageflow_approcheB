package ma.stageflow.application.service;

import ma.stageflow.application.port.CandidatureTraitementRepository;
import ma.stageflow.domain.candidature.Candidature;
import ma.stageflow.domain.candidature.StatutCandidature;
import ma.stageflow.domain.offer.Offre;
import ma.stageflow.domain.statushistory.HistoriqueStatutCandidature;
import ma.stageflow.domain.user.User;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CandidatureTraitementDomainServiceTest {
    private final CandidatureTraitementRepository repository = mock(CandidatureTraitementRepository.class);
    private final AccessScopeService accessScope = mock(AccessScopeService.class);
    private final CandidatureTraitementService service = new CandidatureTraitementService(repository, accessScope);
    private final UUID applicationId = UUID.randomUUID();
    private final Authentication tutor = UsernamePasswordAuthenticationToken.authenticated(
            "tuteur-alpha", "unused", List.of(() -> "ROLE_TUTEUR"));

    @Test
    void domainTransitionsRecordAuthorTimeAndOldAndNewStatuses() {
        User student = mock(User.class);
        User author = mock(User.class);
        Offre offer = mock(Offre.class);
        Candidature application = new Candidature(student, offer, "Lettre fictive");
        Instant firstTransitionAt = Instant.parse("2026-12-31T12:00:00Z");
        Instant secondTransitionAt = firstTransitionAt.plusSeconds(60);

        application.transitionner(author, firstTransitionAt, StatutCandidature.EN_ETUDE);
        application.transitionner(author, secondTransitionAt, StatutCandidature.RETENUE);

        List<HistoriqueStatutCandidature> history = application.getHistoriqueStatuts();
        assertEquals(StatutCandidature.RETENUE, application.getStatut());
        assertEquals(2, history.size());
        assertEquals(author, history.get(0).getAuteur());
        assertEquals(firstTransitionAt, history.get(0).getDateHeure());
        assertEquals(StatutCandidature.SOUMISE, history.get(0).getAncienStatut());
        assertEquals(StatutCandidature.EN_ETUDE, history.get(0).getNouveauStatut());
        assertEquals(author, history.get(1).getAuteur());
        assertEquals(secondTransitionAt, history.get(1).getDateHeure());
        assertEquals(StatutCandidature.EN_ETUDE, history.get(1).getAncienStatut());
        assertEquals(StatutCandidature.RETENUE, history.get(1).getNouveauStatut());
    }

    @Test
    void domainRejectsInvalidTransitionsWithoutChangingStatusOrHistory() {
        Candidature submitted = application();
        User author = mock(User.class);
        Instant dateHeure = Instant.now();
        StatutCandidature forbiddenStatus = StatutCandidature.RETENUE;

        assertThrows(IllegalArgumentException.class, () -> submitted.transitionner(
                author, dateHeure, forbiddenStatus));

        assertEquals(StatutCandidature.SOUMISE, submitted.getStatut());
        assertEquals(0, submitted.getHistoriqueStatuts().size());
    }

    @Test
    void serviceRejectsAnInvalidTransitionWithoutWritingHistory() {
        Candidature submitted = application();
        when(repository.findById(applicationId)).thenReturn(Optional.of(submitted));

        assertThrows(IllegalArgumentException.class,
                () -> service.traiter(tutor, applicationId, StatutCandidature.RETENUE));

        assertEquals(StatutCandidature.SOUMISE, submitted.getStatut());
        assertEquals(0, submitted.getHistoriqueStatuts().size());
        verify(repository, never()).transitioner(any(), any(), any());
    }

    @Test
    void serviceRejectsMissingApplicationWithoutWritingHistory() {
        when(repository.findById(applicationId)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> service.traiter(tutor, applicationId, StatutCandidature.EN_ETUDE));

        verify(repository, never()).transitioner(any(), any(), any());
    }

    private Candidature application() {
        return new Candidature(mock(User.class), mock(Offre.class), "Lettre fictive");
    }
}
