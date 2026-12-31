package ma.stageflow.application.service;

import ma.stageflow.application.port.CandidatureWorkflowRepository;
import ma.stageflow.domain.candidature.Candidature;
import ma.stageflow.domain.candidature.StatutCandidature;
import ma.stageflow.domain.filiere.Filiere;
import ma.stageflow.domain.offer.Offre;
import ma.stageflow.domain.offer.StatutOffre;
import ma.stageflow.domain.user.User;
import ma.stageflow.domain.user.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Unit coverage for US-05 application rules. */
class CandidatureServiceTest {
    private CandidatureWorkflowRepository applications;
    private CandidatureService service;
    private User student;
    private Offre offer;
    private final UUID studentId = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private final UUID offerId = UUID.fromString("22222222-2222-2222-2222-222222222222");

    @BeforeEach
    void setUp() {
        applications = mock(CandidatureWorkflowRepository.class);
        service = new CandidatureService(applications);
        student = new User("etudiant-info", "encoded", UserRole.ETUDIANT,
                new Filiere("INFO", "Informatique"), null);
        offer = mock(Offre.class);
        when(offer.getFiliereCiblee()).thenReturn(student.getFiliere());
        when(offer.getStatut()).thenReturn(StatutOffre.PUBLIEE);
        when(applications.findStudentById(studentId)).thenReturn(Optional.of(student));
        when(applications.findOfferById(offerId))
                .thenReturn(Optional.of(offer));
        when(applications.existsByStudentAndOffer(studentId, offerId)).thenReturn(false);
        when(applications.countActiveByStudent(studentId)).thenReturn(0L);
    }

    @Test
    void ca01RejectsMissingOrBlankMotivationLetter() {
        assertThrows(IllegalArgumentException.class, () -> service.candidater(studentId, offerId, null));
        assertThrows(IllegalArgumentException.class, () -> service.candidater(studentId, offerId, " \t "));
        verify(applications, never()).save(org.mockito.ArgumentMatchers.any(Candidature.class));
    }

    @Test
    void ca01CreatesSubmittedApplicationWithProvidedLetter() {
        String letter = "Je souhaite effectuer ce stage.";
        when(applications.save(org.mockito.ArgumentMatchers.any(Candidature.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Candidature result = service.candidater(studentId, offerId, letter);

        assertEquals(letter, result.getLettreMotivation());
        assertEquals(StatutCandidature.SOUMISE, result.getStatut());
        verify(applications).save(result);
    }

    @Test
    void ca02RejectsUnpublishedOffer() {
        when(offer.getStatut()).thenReturn(StatutOffre.BROUILLON);

        assertThrows(IllegalArgumentException.class,
                () -> service.candidater(studentId, offerId, "Motivation"));

        verify(applications, never()).save(org.mockito.ArgumentMatchers.any(Candidature.class));
    }

    @Test
    void ca02RejectsOfferForAnotherProgram() {
        when(offer.getFiliereCiblee()).thenReturn(new Filiere("RESEAUX", "Réseaux"));

        assertThrows(IllegalArgumentException.class,
                () -> service.candidater(studentId, offerId, "Motivation"));

        verify(applications, never()).save(org.mockito.ArgumentMatchers.any(Candidature.class));
    }

    @Test
    void ca03RejectsExistingStudentOfferPair() {
        when(applications.existsByStudentAndOffer(studentId, offerId)).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> service.candidater(studentId, offerId, "Motivation"));

        verify(applications, never()).save(org.mockito.ArgumentMatchers.any(Candidature.class));
    }

    @Test
    void ca04RejectsDepositWhenFiveApplicationsAreActive() {
        when(applications.countActiveByStudent(studentId)).thenReturn(5L);

        assertThrows(IllegalArgumentException.class,
                () -> service.candidater(studentId, offerId, "Motivation"));

        verify(applications, never()).save(org.mockito.ArgumentMatchers.any(Candidature.class));
    }

    @Test
    void rejectsExistingUserWhoDoesNotHaveStudentRole() {
        User tutor = new User("tuteur-alpha", "encoded", UserRole.TUTEUR, null, null);
        when(applications.findStudentById(studentId)).thenReturn(Optional.of(tutor));

        assertThrows(IllegalArgumentException.class,
                () -> service.candidater(studentId, offerId, "Motivation"));

        verify(applications, never()).save(org.mockito.ArgumentMatchers.any(Candidature.class));
    }

}
