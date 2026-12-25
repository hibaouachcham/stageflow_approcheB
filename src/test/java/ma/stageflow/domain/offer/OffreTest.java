package ma.stageflow.domain.offer;

import ma.stageflow.domain.entreprise.Entreprise;
import ma.stageflow.domain.filiere.Filiere;
import ma.stageflow.domain.user.User;
import ma.stageflow.domain.user.UserRole;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Unit tests for US-02 domain creation, submission and status history. */
class OffreTest {
    private static final Instant SUBMISSION_TIME = Instant.parse("2026-12-24T12:00:00Z");

    @Test
    void creationInitializesAllOfferDataAndDraftStatus() {
        Offre offer = offer();

        assertEquals("Stage réseau", offer.getTitre());
        assertEquals("Déployer un réseau de test", offer.getDescription());
        assertEquals("INFO", offer.getFiliereCiblee().getIdentifiant());
        assertEquals(12, offer.getDureeSemaines());
        assertEquals("Rabat", offer.getLieu());
        assertEquals(2, offer.getNombrePostes());
        assertEquals(StatutOffre.BROUILLON, offer.getStatut());
        assertEquals(0, offer.getHistoriqueStatuts().size());
    }

    @Test
    void submissionChangesDraftToSubmitted() {
        Offre offer = offer();

        offer.soumettre(tutor(), SUBMISSION_TIME);

        assertEquals(StatutOffre.SOUMISE, offer.getStatut());
    }

    @Test
    void submissionHistoryStoresActorTimeAndBothStatuses() {
        User actor = tutor();
        Offre offer = offer();

        offer.soumettre(actor, SUBMISSION_TIME);

        assertEquals(1, offer.getHistoriqueStatuts().size());
        var history = offer.getHistoriqueStatuts().getFirst();
        assertEquals(actor, history.getAuteur());
        assertEquals(SUBMISSION_TIME, history.getDateHeure());
        assertEquals(StatutOffre.BROUILLON, history.getAncienStatut());
        assertEquals(StatutOffre.SOUMISE, history.getNouveauStatut());
    }

    @Test
    void submittedOfferCannotBeSubmittedAgain() {
        Offre offer = offer();
        offer.soumettre(tutor(), SUBMISSION_TIME);
        User actor = tutor();

        assertThrows(IllegalStateException.class, () -> offer.soumettre(actor, SUBMISSION_TIME));
        assertEquals(1, offer.getHistoriqueStatuts().size());
    }

    private Offre offer() {
        return new Offre(tutor(), new Entreprise("ALPHA", "Entreprise Alpha"),
                new Filiere("INFO", "Informatique"),
                new OffreDetails("Stage réseau", "Déployer un réseau de test", 12, "Rabat", 2));
    }

    private User tutor() {
        return new User("tuteur-alpha", "encoded-test-value", UserRole.TUTEUR,
                null, new Entreprise("ALPHA", "Entreprise Alpha"));
    }
}
