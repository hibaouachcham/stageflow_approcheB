package ma.stageflow.domain.candidature;

import ma.stageflow.domain.entreprise.Entreprise;
import ma.stageflow.domain.filiere.Filiere;
import ma.stageflow.domain.offer.Offre;
import ma.stageflow.domain.offer.OffreDetails;
import ma.stageflow.domain.statushistory.HistoriqueStatutCandidature;
import ma.stageflow.domain.user.User;
import ma.stageflow.domain.user.UserRole;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CandidatureAcceptationDomainTest {
    private static final Instant NOW = Instant.parse("2026-12-31T12:00:00Z");

    @Test
    void ca01AndCa02AssignPostToRetainedApplicationWithoutChangingItsStatus() {
        User student = student("etudiant-info");
        Candidature application = application(student, StatutCandidature.RETENUE);
        int historyCountBefore = application.getHistoriqueStatuts().size();

        application.attribuerPoste();

        assertTrue(application.isPosteAttribue());
        assertEquals(StatutCandidature.RETENUE, application.getStatut());
        assertEquals(historyCountBefore, application.getHistoriqueStatuts().size(),
                "assigning the post does not create a status transition");
    }

    @Test
    void ca02RejectsAssigningTheSameApplicationTwice() {
        Candidature application = application(student("etudiant-info"), StatutCandidature.RETENUE);
        application.attribuerPoste();

        assertThrows(IllegalStateException.class, application::attribuerPoste);
        assertTrue(application.isPosteAttribue());
    }

    @Test
    void ca03AutomaticWithdrawalRecordsEachActiveOldStatusAndKeepsStudentAsAuthor() {
        User student = student("etudiant-info");
        List<StatutCandidature> activeStatuses = List.of(
                StatutCandidature.SOUMISE,
                StatutCandidature.EN_ETUDE,
                StatutCandidature.RETENUE);

        for (StatutCandidature status : activeStatuses) {
            Candidature application = application(student, status);
            int historyCountBefore = application.getHistoriqueStatuts().size();
            application.retirerAutomatiquement(student, NOW);

            assertEquals(StatutCandidature.RETIREE, application.getStatut());
            assertEquals(historyCountBefore + 1, application.getHistoriqueStatuts().size());
            HistoriqueStatutCandidature history = application.getHistoriqueStatuts().getLast();
            assertEquals(student, history.getAuteur());
            assertEquals(NOW, history.getDateHeure());
            assertEquals(status, history.getAncienStatut());
            assertEquals(StatutCandidature.RETIREE, history.getNouveauStatut());
        }
    }

    @Test
    void ca03OrdinaryTransitionStillCannotManuallyWithdrawRetainedApplication() {
        User student = student("etudiant-info");
        Candidature application = application(student, StatutCandidature.RETENUE);
        int historyCountBefore = application.getHistoriqueStatuts().size();

        assertFalse(application.transitionAutorisee(StatutCandidature.RETIREE));
        assertThrows(IllegalArgumentException.class,
                () -> application.transitionner(student, NOW, StatutCandidature.RETIREE));
        assertEquals(StatutCandidature.RETENUE, application.getStatut());
        assertEquals(historyCountBefore, application.getHistoriqueStatuts().size());
    }

    private Candidature application(User student, StatutCandidature status) {
        Filiere program = new Filiere("INFO", "Informatique");
        Entreprise company = new Entreprise("ALPHA", "Entreprise Alpha");
        User tutor = new User("tuteur-alpha", "encoded", UserRole.TUTEUR, null, company);
        Offre offer = new Offre(tutor, company, program,
                new OffreDetails("Offre de test", "Description de test", 12, "Rabat", 1));
        Candidature application = new Candidature(student, offer, "Lettre de motivation de test.");
        if (status == StatutCandidature.EN_ETUDE || status == StatutCandidature.RETENUE
                || status == StatutCandidature.REFUSEE) {
            application.transitionner(tutor, NOW.minusSeconds(2), StatutCandidature.EN_ETUDE);
        }
        if (status == StatutCandidature.RETENUE || status == StatutCandidature.REFUSEE) {
            application.transitionner(tutor, NOW.minusSeconds(1), status);
        }
        return application;
    }

    private User student(String login) {
        return new User(login, "encoded", UserRole.ETUDIANT,
                new Filiere("INFO", "Informatique"), null);
    }
}
