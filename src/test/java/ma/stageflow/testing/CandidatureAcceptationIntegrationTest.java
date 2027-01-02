package ma.stageflow.testing;

import ma.stageflow.application.command.OffreCommand;
import ma.stageflow.application.port.CandidatureAcceptationRepository;
import ma.stageflow.application.service.CandidatureAcceptationService;
import ma.stageflow.application.service.CandidatureService;
import ma.stageflow.application.service.CandidatureTraitementService;
import ma.stageflow.application.service.OffreExamenService;
import ma.stageflow.application.service.OffreService;
import ma.stageflow.domain.candidature.Candidature;
import ma.stageflow.domain.candidature.StatutCandidature;
import ma.stageflow.domain.offer.Offre;
import ma.stageflow.domain.offer.StatutOffre;
import ma.stageflow.domain.user.User;
import ma.stageflow.domain.user.UserRole;
import ma.stageflow.persistence.repository.CandidatureRepository;
import ma.stageflow.persistence.repository.FiliereRepository;
import ma.stageflow.persistence.repository.OffreRepository;
import ma.stageflow.persistence.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.util.List;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.reset;

/** H2 integration coverage for US-07 CA01 to CA06. */
@SpringBootTest(properties =
        "spring.datasource.url=jdbc:h2:mem:stageflow_candidature_acceptation_integration;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE")
@ActiveProfiles("test")
class CandidatureAcceptationIntegrationTest {
    private final CandidatureAcceptationService acceptation;
    private final CandidatureService depot;
    private final CandidatureTraitementService traitement;
    private final OffreService tuteurOffres;
    private final OffreExamenService responsableOffres;
    private final CandidatureRepository candidatures;
    private final OffreRepository offres;
    private final UserRepository utilisateurs;
    private final FiliereRepository filieres;
    private final JdbcTemplate jdbc;

    @MockitoSpyBean
    private CandidatureAcceptationRepository acceptanceRepository;

    @Autowired
    CandidatureAcceptationIntegrationTest(CandidatureAcceptationService acceptation,
            CandidatureService depot, CandidatureTraitementService traitement,
            OffreService tuteurOffres, OffreExamenService responsableOffres,
            CandidatureRepository candidatures, OffreRepository offres, UserRepository utilisateurs,
            FiliereRepository filieres, JdbcTemplate jdbc) {
        this.acceptation = acceptation;
        this.depot = depot;
        this.traitement = traitement;
        this.tuteurOffres = tuteurOffres;
        this.responsableOffres = responsableOffres;
        this.candidatures = candidatures;
        this.offres = offres;
        this.utilisateurs = utilisateurs;
        this.filieres = filieres;
        this.jdbc = jdbc;
    }

    @BeforeEach
    void clearApplicationsAndResetRepositorySpy() {
        jdbc.update("delete from historique_statuts_candidature");
        candidatures.deleteAllInBatch();
        reset(acceptanceRepository);
    }

    @Test
    void ca01Ca02Ca03AndCa06PersistAssignmentAutomaticWithdrawalsAndTheirHistories() {
        User student = student("etudiant-info");
        Candidature selected = createRetained(student, "INFO", 1);
        Candidature submitted = createSubmitted(student, "INFO", 1);
        Candidature inReview = createRetainedAtState(student, "INFO", 1, StatutCandidature.EN_ETUDE);
        Candidature otherRetained = createRetained(student, "INFO", 1);
        Candidature refused = createRefused(student, "INFO");
        Candidature alreadyWithdrawn = createSubmitted(student, "INFO", 1);
        jdbc.update("update candidatures set statut = 'RETIREE' where id = ?", alreadyWithdrawn.getId());

        long refusedHistoryBefore = historyCount(refused.getId());
        long withdrawnHistoryBefore = historyCount(alreadyWithdrawn.getId());
        long selectedHistoryBefore = historyCount(selected.getId());
        UUID selectedOfferId = selected.getOffre().getId();
        Authentication actor = actor(student.getLogin(), "ETUDIANT");

        acceptation.accepter(actor, selected.getId());

        Candidature selectedAfter = candidatures.findById(selected.getId()).orElseThrow();
        assertTrue(selectedAfter.isPosteAttribue());
        assertEquals(StatutCandidature.RETENUE, selectedAfter.getStatut());
        assertEquals(StatutCandidature.RETIREE, candidatures.findById(submitted.getId()).orElseThrow().getStatut());
        assertEquals(StatutCandidature.RETIREE, candidatures.findById(inReview.getId()).orElseThrow().getStatut());
        assertEquals(StatutCandidature.RETIREE,
                candidatures.findById(otherRetained.getId()).orElseThrow().getStatut());
        assertEquals(StatutCandidature.REFUSEE, candidatures.findById(refused.getId()).orElseThrow().getStatut());
        assertEquals(StatutCandidature.RETIREE,
                candidatures.findById(alreadyWithdrawn.getId()).orElseThrow().getStatut());
        assertEquals(refusedHistoryBefore, historyCount(refused.getId()));
        assertEquals(withdrawnHistoryBefore, historyCount(alreadyWithdrawn.getId()));

        assertEquals(selectedHistoryBefore, historyCount(selected.getId()),
                "assignment keeps RETENUE and adds no candidature status history");
        assertHistory(submitted.getId(), "SOUMISE", "RETIREE");
        assertHistory(inReview.getId(), "EN_ETUDE", "RETIREE");
        assertHistory(otherRetained.getId(), "RETENUE", "RETIREE");
        assertOfferHistory(selectedOfferId, student.getLogin(), "PUBLIEE", "POURVUE");
    }

    @Test
    void ca04KeepsOfferPublishedUntilItsLastPostIsAssigned() {
        User firstStudent = student("etudiant-info");
        User secondStudent = createStudent("second");
        User thirdStudent = createStudent("third");
        Offre offer = createPublishedOffer("INFO", 2);
        Candidature first = createRetainedForOffer(firstStudent, offer);
        Candidature second = createRetainedForOffer(secondStudent, offer);
        Candidature third = createRetainedForOffer(thirdStudent, offer);

        acceptation.accepter(actor(firstStudent.getLogin(), "ETUDIANT"), first.getId());
        assertEquals(StatutOffre.PUBLIEE, offres.findById(offer.getId()).orElseThrow().getStatut());
        assertEquals(1L, attributedCount(offer.getId()));

        acceptation.accepter(actor(secondStudent.getLogin(), "ETUDIANT"), second.getId());
        assertEquals(StatutOffre.POURVUE, offres.findById(offer.getId()).orElseThrow().getStatut());
        assertEquals(2L, attributedCount(offer.getId()));
        assertOfferHistory(offer.getId(), secondStudent.getLogin(), "PUBLIEE", "POURVUE");

        long thirdHistoryBefore = historyCount(third.getId());
        Authentication thirdStudentActor = actor(thirdStudent.getLogin(), "ETUDIANT");
        UUID thirdId = third.getId();
        assertThrows(IllegalArgumentException.class,
                () -> acceptation.accepter(thirdStudentActor, thirdId));
        assertFalse(candidatures.findById(third.getId()).orElseThrow().isPosteAttribue());
        assertEquals(2L, attributedCount(offer.getId()));
        assertEquals(thirdHistoryBefore, historyCount(third.getId()));
    }

    @Test
    void ca05RejectsForeignOwnerWrongStatusAndSecondAcceptanceWithoutMutation() {
        User owner = student("etudiant-info");
        User otherStudent = student("etudiant-reseaux");
        Candidature foreign = createRetained(otherStudent, "RESEAUX", 1);
        Candidature submitted = createSubmitted(owner, "INFO", 1);
        Candidature selected = createRetained(owner, "INFO", 1);
        long submittedHistoryBefore = historyCount(submitted.getId());

        Authentication foreignAttemptActor = actor(owner.getLogin(), "ETUDIANT");
        UUID foreignId = foreign.getId();
        assertThrows(AccessDeniedException.class,
                () -> acceptation.accepter(foreignAttemptActor, foreignId));
        Authentication submittedAttemptActor = actor(owner.getLogin(), "ETUDIANT");
        UUID submittedId = submitted.getId();
        assertThrows(IllegalArgumentException.class,
                () -> acceptation.accepter(submittedAttemptActor, submittedId));
        assertEquals(StatutCandidature.SOUMISE,
                candidatures.findById(submitted.getId()).orElseThrow().getStatut());
        assertEquals(submittedHistoryBefore, historyCount(submitted.getId()));

        acceptation.accepter(actor(owner.getLogin(), "ETUDIANT"), selected.getId());
        long historyAfterFirstAcceptance = historyCount(selected.getId());
        Authentication secondAttemptActor = actor(owner.getLogin(), "ETUDIANT");
        UUID selectedId = selected.getId();
        assertThrows(IllegalArgumentException.class,
                () -> acceptation.accepter(secondAttemptActor, selectedId));

        assertFalse(candidatures.findById(foreign.getId()).orElseThrow().isPosteAttribue());
        assertEquals(StatutCandidature.RETIREE,
                candidatures.findById(submitted.getId()).orElseThrow().getStatut());
        assertEquals(submittedHistoryBefore + 1, historyCount(submitted.getId()));
        assertEquals(StatutCandidature.RETENUE,
                candidatures.findById(selected.getId()).orElseThrow().getStatut());
        assertTrue(candidatures.findById(selected.getId()).orElseThrow().isPosteAttribue());
        assertEquals(historyAfterFirstAcceptance, historyCount(selected.getId()));
    }

    @Test
    void failureWhileSavingOfferRollsBackAssignmentWithdrawalsAndHistories() {
        User student = student("etudiant-info");
        Candidature selected = createRetained(student, "INFO", 1);
        Candidature anotherActive = createSubmitted(student, "INFO", 1);
        UUID offerId = selected.getOffre().getId();
        long selectedHistoryBefore = historyCount(selected.getId());
        long otherHistoryBefore = historyCount(anotherActive.getId());
        long offerHistoryBefore = offerHistoryCount(offerId);
        Set<UUID> savedCandidateIds = new HashSet<>();

        doAnswer(invocation -> {
            Candidature changed = invocation.getArgument(0);
            savedCandidateIds.add(changed.getId());
            return invocation.callRealMethod();
        }).when(acceptanceRepository).saveCandidature(any(Candidature.class));
        doAnswer(invocation -> {
            assertTrue(savedCandidateIds.contains(selected.getId()),
                    "selected candidature must be saved before the simulated offer failure");
            assertTrue(savedCandidateIds.contains(anotherActive.getId()),
                    "automatic withdrawal must be saved before the simulated offer failure");
            throw new IllegalStateException("Échec de persistance simulé.");
        }).when(acceptanceRepository).saveOffre(any(Offre.class));

        Authentication studentActor = actor(student.getLogin(), "ETUDIANT");
        UUID selectedId = selected.getId();
        InvalidDataAccessApiUsageException failure = assertThrows(InvalidDataAccessApiUsageException.class,
                () -> acceptation.accepter(studentActor, selectedId));
        assertTrue(failure.getRootCause() instanceof IllegalStateException,
                "la cause racine doit être l'échec de persistance simulé");

        assertFalse(candidatures.findById(selected.getId()).orElseThrow().isPosteAttribue());
        assertEquals(StatutCandidature.RETENUE, candidatures.findById(selected.getId()).orElseThrow().getStatut());
        assertEquals(StatutCandidature.SOUMISE,
                candidatures.findById(anotherActive.getId()).orElseThrow().getStatut());
        assertEquals(StatutOffre.PUBLIEE,
                offres.findById(offerId).orElseThrow().getStatut());
        assertEquals(selectedHistoryBefore, historyCount(selected.getId()));
        assertEquals(otherHistoryBefore, historyCount(anotherActive.getId()));
        assertEquals(offerHistoryBefore, offerHistoryCount(offerId));
    }

    private Candidature createSubmitted(User student, String program, int positions) {
        Offre offer = createPublishedOffer(program, positions);
        return depot.candidater(student.getId(), offer.getId(), "Lettre de test " + UUID.randomUUID());
    }

    private Candidature createRetained(User student, String program, int positions) {
        return createRetainedForOffer(student, createPublishedOffer(program, positions));
    }

    private Candidature createRetainedAtState(User student, String program, int positions,
                                               StatutCandidature status) {
        Offre offer = createPublishedOffer(program, positions);
        Candidature application = depot.candidater(student.getId(), offer.getId(), "Lettre de test");
        traitement.traiter(actor(tutorLogin(), "TUTEUR"), application.getId(), StatutCandidature.EN_ETUDE);
        if (status == StatutCandidature.RETENUE) {
            traitement.traiter(actor(tutorLogin(), "TUTEUR"), application.getId(), StatutCandidature.RETENUE);
        }
        return candidatures.findById(application.getId()).orElseThrow();
    }

    private Candidature createRetainedForOffer(User student, Offre offer) {
        Candidature application = depot.candidater(student.getId(), offer.getId(), "Lettre de test " + UUID.randomUUID());
        Authentication tutor = actor(tutorLogin(), "TUTEUR");
        traitement.traiter(tutor, application.getId(), StatutCandidature.EN_ETUDE);
        traitement.traiter(tutor, application.getId(), StatutCandidature.RETENUE);
        return candidatures.findById(application.getId()).orElseThrow();
    }

    private Candidature createRefused(User student, String program) {
        Offre offer = createPublishedOffer(program, 1);
        Candidature application = depot.candidater(student.getId(), offer.getId(), "Lettre de refus de test");
        Authentication tutor = actor(tutorLogin(), "TUTEUR");
        traitement.traiter(tutor, application.getId(), StatutCandidature.EN_ETUDE);
        traitement.traiter(tutor, application.getId(), StatutCandidature.REFUSEE);
        return candidatures.findById(application.getId()).orElseThrow();
    }

    private Offre createPublishedOffer(String program, int positions) {
        String suffix = UUID.randomUUID().toString();
        Offre offer = tuteurOffres.creerOffre(actor("tuteur-alpha", "TUTEUR"),
                new OffreCommand("US07 " + suffix, "Description " + suffix, program,
                        12, "Rabat", positions));
        tuteurOffres.soumettreBrouillon(actor("tuteur-alpha", "TUTEUR"), offer.getId());
        responsableOffres.publier(actor("RESEAUX".equals(program)
                ? "responsable-reseaux" : "responsable-info", "RESPONSABLE"), offer.getId());
        return offres.findById(offer.getId()).orElseThrow();
    }

    private User createStudent(String suffix) {
        String login = "us07-student-" + suffix + "-" + UUID.randomUUID();
        User student = new User(login, "encoded-test-fixture", UserRole.ETUDIANT,
                filieres.findById("INFO").orElseThrow(), null);
        return utilisateurs.saveAndFlush(student);
    }

    private User student(String login) {
        return utilisateurs.findByLogin(login).orElseThrow();
    }

    private String tutorLogin() {
        return "tuteur-alpha";
    }

    private Authentication actor(String login, String role) {
        return UsernamePasswordAuthenticationToken.authenticated(login, "unused",
                List.of(new SimpleGrantedAuthority("ROLE_" + role)));
    }

    private long historyCount(UUID candidatureId) {
        return jdbc.queryForObject("select count(*) from historique_statuts_candidature where candidature_id = ?",
                Long.class, candidatureId);
    }

    private long offerHistoryCount(UUID offerId) {
        return jdbc.queryForObject("select count(*) from historique_statuts_offre where offre_id = ?",
                Long.class, offerId);
    }

    private long attributedCount(UUID offerId) {
        return jdbc.queryForObject("select count(*) from candidatures where offre_id = ? and poste_attribue = true",
                Long.class, offerId);
    }

    private void assertHistory(UUID candidatureId, String oldStatus, String newStatus) {
        List<Map<String, Object>> rows = jdbc.queryForList(
                "select h.ancien_statut, h.nouveau_statut, h.date_heure, u.login "
                        + "from historique_statuts_candidature h join utilisateurs u on u.id = h.auteur_id "
                        + "where h.candidature_id = ? and h.ancien_statut = ? and h.nouveau_statut = ?",
                candidatureId, oldStatus, newStatus);
        assertEquals(1, rows.size());
        assertNotNull(rows.getFirst().get("DATE_HEURE"));
        assertEquals("etudiant-info", rows.getFirst().get("LOGIN"));
    }

    private void assertOfferHistory(UUID offerId, String actorLogin, String oldStatus, String newStatus) {
        List<Map<String, Object>> rows = jdbc.queryForList(
                "select h.ancien_statut, h.nouveau_statut, h.date_heure, u.login "
                        + "from historique_statuts_offre h join utilisateurs u on u.id = h.auteur_id "
                        + "where h.offre_id = ? and h.ancien_statut = ? and h.nouveau_statut = ?",
                offerId, oldStatus, newStatus);
        assertEquals(1, rows.size());
        assertNotNull(rows.getFirst().get("DATE_HEURE"));
        assertEquals(actorLogin, rows.getFirst().get("LOGIN"));
    }
}
