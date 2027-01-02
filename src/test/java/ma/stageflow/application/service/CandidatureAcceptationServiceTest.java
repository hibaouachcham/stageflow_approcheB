package ma.stageflow.application.service;

import ma.stageflow.application.port.AccessScopeRepository;
import ma.stageflow.application.port.CandidatureAcceptationRepository;
import ma.stageflow.domain.candidature.Candidature;
import ma.stageflow.domain.candidature.StatutCandidature;
import ma.stageflow.domain.entreprise.Entreprise;
import ma.stageflow.domain.filiere.Filiere;
import ma.stageflow.domain.offer.Offre;
import ma.stageflow.domain.offer.OffreDetails;
import ma.stageflow.domain.offer.StatutOffre;
import ma.stageflow.domain.user.User;
import ma.stageflow.domain.user.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CandidatureAcceptationServiceTest {
    private static final UUID STUDENT_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID OFFER_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final UUID APPLICATION_ID = UUID.fromString("33333333-3333-3333-3333-333333333333");
    private static final Instant NOW = Instant.parse("2026-12-31T12:00:00Z");

    private CandidatureAcceptationRepository acceptations;
    private AccessScopeRepository accessScopes;
    private AccessScopeService accessScope;
    private CandidatureAcceptationService service;
    private User student;
    private Offre offer;
    private Candidature selected;

    @BeforeEach
    void setUp() {
        acceptations = mock(CandidatureAcceptationRepository.class);
        accessScopes = mock(AccessScopeRepository.class);
        accessScope = new AccessScopeService(accessScopes);
        service = new CandidatureAcceptationService(acceptations, accessScope);

        student = mock(User.class);
        when(student.getId()).thenReturn(STUDENT_ID);
        when(student.getLogin()).thenReturn("etudiant-info");
        when(student.getRole()).thenReturn(UserRole.ETUDIANT);
        offer = publishedOffer(3);
        selected = application(student, offer, StatutCandidature.RETENUE);

        when(acceptations.findStudentByLoginForUpdate("etudiant-info"))
                .thenReturn(Optional.of(student));
        when(acceptations.findCandidatureByIdForUpdate(APPLICATION_ID))
                .thenReturn(Optional.of(selected));
        when(acceptations.findOffreByIdForUpdate(OFFER_ID)).thenReturn(Optional.of(offer));
        when(acceptations.findActiveByStudentIdForUpdate(STUDENT_ID)).thenReturn(List.of(selected));
        when(accessScopes.isApplicationOwnedByStudent(APPLICATION_ID.toString(), "etudiant-info"))
                .thenReturn(true);
        when(acceptations.countAttributedPostsByOffreId(OFFER_ID)).thenReturn(0L);
        when(acceptations.saveCandidature(any(Candidature.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(acceptations.saveOffre(any(Offre.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void ca01Ca02AcceptsOwnedRetainedApplicationAndAssignsExactlyOnePost() {
        Authentication actor = actor("etudiant-info");
        service.accepter(actor, APPLICATION_ID);

        assertTrue(selected.isPosteAttribue());
        assertEquals(StatutCandidature.RETENUE, selected.getStatut());
        assertEquals(StatutOffre.PUBLIEE, offer.getStatut());
        verify(accessScopes).isApplicationOwnedByStudent(APPLICATION_ID.toString(), "etudiant-info");
        verify(acceptations).saveCandidature(selected);
    }

    @Test
    void ca03AutomaticallyWithdrawsEachOtherActiveApplicationButNotTerminalOnes() {
        Candidature submitted = application(student, publishedOffer(1), StatutCandidature.SOUMISE);
        Candidature inReview = application(student, publishedOffer(1), StatutCandidature.EN_ETUDE);
        Candidature otherRetained = application(student, publishedOffer(1), StatutCandidature.RETENUE);
        Candidature refused = application(student, publishedOffer(1), StatutCandidature.REFUSEE);
        Candidature alreadyWithdrawn = application(student, publishedOffer(1), StatutCandidature.RETIREE);
        when(acceptations.findActiveByStudentIdForUpdate(STUDENT_ID))
                .thenReturn(List.of(selected, submitted, inReview, otherRetained));

        service.accepter(actor("etudiant-info"), APPLICATION_ID);

        assertEquals(StatutCandidature.RETENUE, selected.getStatut());
        assertTrue(selected.isPosteAttribue());
        for (Candidature application : List.of(submitted, inReview, otherRetained)) {
            assertEquals(StatutCandidature.RETIREE, application.getStatut());
            verify(acceptations).saveCandidature(application);
        }
        assertEquals(StatutCandidature.REFUSEE, refused.getStatut());
        assertEquals(StatutCandidature.RETIREE, alreadyWithdrawn.getStatut());
        verify(acceptations, never()).saveCandidature(refused);
        verify(acceptations, never()).saveCandidature(alreadyWithdrawn);
    }

    @Test
    void ca04MarksOfferForvueOnlyWhenThisAssignmentFillsItsLastPost() {
        when(acceptations.countAttributedPostsByOffreId(OFFER_ID)).thenReturn(2L);

        service.accepter(actor("etudiant-info"), APPLICATION_ID);

        assertTrue(selected.isPosteAttribue());
        assertEquals(StatutOffre.POURVUE, offer.getStatut());
        verify(acceptations).saveOffre(offer);
    }

    @Test
    void ca05RejectsAnotherStudentsApplicationBeforeLoadingIt() {
        User foreignStudent = new User("etudiant-reseaux", "encoded", UserRole.ETUDIANT,
                new Filiere("RESEAUX", "Réseaux"), null);
        Candidature foreignApplication = application(foreignStudent, offer, StatutCandidature.RETENUE);
        when(acceptations.findCandidatureByIdForUpdate(APPLICATION_ID))
                .thenReturn(Optional.of(foreignApplication));
        when(accessScopes.isApplicationOwnedByStudent(APPLICATION_ID.toString(), "etudiant-info"))
                .thenReturn(false);

        Authentication studentActor = actor("etudiant-info");
        assertThrows(AccessDeniedException.class,
                () -> service.accepter(studentActor, APPLICATION_ID));

        verify(accessScopes).isApplicationOwnedByStudent(APPLICATION_ID.toString(), "etudiant-info");
        verify(acceptations, never()).findCandidatureByIdForUpdate(any(UUID.class));
        verify(acceptations, never()).saveCandidature(any(Candidature.class));
        verify(acceptations, never()).saveOffre(any(Offre.class));
    }

    @Test
    void ca05RejectsApplicationThatIsNotRetainedWithoutMutation() {
        Candidature submitted = application(student, offer, StatutCandidature.SOUMISE);
        when(acceptations.findCandidatureByIdForUpdate(APPLICATION_ID)).thenReturn(Optional.of(submitted));

        Authentication studentActor = actor("etudiant-info");
        assertThrows(IllegalArgumentException.class,
                () -> service.accepter(studentActor, APPLICATION_ID));

        assertFalse(submitted.isPosteAttribue());
        verify(acceptations, never()).saveCandidature(any(Candidature.class));
        verify(acceptations, never()).saveOffre(any(Offre.class));
    }

    @Test
    void ca02AndCa05RejectAlreadyAssignedApplicationAndOfferWithoutVacancy() {
        selected.attribuerPoste();
        Authentication alreadyAssignedActor = actor("etudiant-info");
        assertThrows(IllegalArgumentException.class,
                () -> service.accepter(alreadyAssignedActor, APPLICATION_ID));
        verify(acceptations, never()).saveCandidature(any(Candidature.class));

        Candidature unassigned = application(student, offer, StatutCandidature.RETENUE);
        when(acceptations.findCandidatureByIdForUpdate(APPLICATION_ID)).thenReturn(Optional.of(unassigned));
        when(acceptations.findActiveByStudentIdForUpdate(STUDENT_ID)).thenReturn(List.of(unassigned));
        when(acceptations.countAttributedPostsByOffreId(OFFER_ID)).thenReturn(3L);

        Authentication noVacancyActor = actor("etudiant-info");
        assertThrows(IllegalArgumentException.class,
                () -> service.accepter(noVacancyActor, APPLICATION_ID));

        assertFalse(unassigned.isPosteAttribue());
        verify(acceptations, never()).saveCandidature(any(Candidature.class));
    }

    private Authentication actor(String login) {
        return UsernamePasswordAuthenticationToken.authenticated(login, "unused",
                List.of(new SimpleGrantedAuthority("ROLE_ETUDIANT")));
    }

    private Candidature application(User applicant, Offre applicationOffer, StatutCandidature status) {
        User tutor = new User("tuteur-alpha", "encoded", UserRole.TUTEUR, null,
                new Entreprise("ALPHA", "Entreprise Alpha"));
        Candidature application = new Candidature(applicant, applicationOffer,
                "Lettre de motivation de test.");
        if (status == StatutCandidature.EN_ETUDE || status == StatutCandidature.RETENUE
                || status == StatutCandidature.REFUSEE) {
            application.transitionner(tutor, NOW.minusSeconds(2), StatutCandidature.EN_ETUDE);
        }
        if (status == StatutCandidature.RETENUE || status == StatutCandidature.REFUSEE) {
            application.transitionner(tutor, NOW.minusSeconds(1), status);
        }
        if (status == StatutCandidature.RETIREE) {
            application.retirerAutomatiquement(applicant, NOW.minusSeconds(1));
        }
        return application;
    }

    private Offre publishedOffer(int positions) {
        Filiere program = new Filiere("INFO", "Informatique");
        Entreprise company = new Entreprise("ALPHA", "Entreprise Alpha");
        User tutor = new User("tuteur-alpha", "encoded", UserRole.TUTEUR, null, company);
        User manager = new User("responsable-info", "encoded", UserRole.RESPONSABLE, program, null);
        Offre result = new Offre(tutor, company, program,
                new OffreDetails("Offre US-07", "Description de test", 12, "Rabat", positions));
        ReflectionTestUtils.setField(result, "id", OFFER_ID);
        result.soumettre(manager, NOW.minusSeconds(2));
        result.publier(manager, NOW.minusSeconds(1));
        return result;
    }
}
