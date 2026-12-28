package ma.stageflow.domain.offer;

import ma.stageflow.domain.entreprise.Entreprise;
import ma.stageflow.domain.filiere.Filiere;
import ma.stageflow.domain.user.User;
import ma.stageflow.domain.user.UserRole;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Domain transition tests for US-03 publication, rejection and reason lifecycle. */
class OffreExamenTest {
    private static final Instant ACTION_TIME = Instant.parse("2026-12-25T12:00:00Z");

    @Test
    void publicationChangesSubmittedOfferToPublishedAndRecordsTransition() {
        Offre offer = submittedOffer();
        User manager = manager();

        offer.publier(manager, ACTION_TIME);

        assertEquals(StatutOffre.PUBLIEE, offer.getStatut());
        assertEquals(List.of(
                        new HistorySnapshot(tutor().getLogin(), ACTION_TIME.minusSeconds(60),
                                StatutOffre.BROUILLON, StatutOffre.SOUMISE, null),
                        new HistorySnapshot(manager.getLogin(), ACTION_TIME,
                        StatutOffre.SOUMISE, StatutOffre.PUBLIEE, null)),
                historySnapshots(offer));
    }

    @Test
    void rejectionReturnsOfferToDraftAndStoresCurrentAndHistoricalReason() {
        Offre offer = submittedOffer();
        User manager = manager();
        String reason = "Compétences attendues à préciser.";

        offer.refuser(manager, ACTION_TIME, reason);

        assertEquals(StatutOffre.BROUILLON, offer.getStatut());
        assertEquals(reason, offer.getMotifRefus());
        assertEquals(List.of(
                        new HistorySnapshot(tutor().getLogin(), ACTION_TIME.minusSeconds(60),
                                StatutOffre.BROUILLON, StatutOffre.SOUMISE, null),
                        new HistorySnapshot(manager.getLogin(), ACTION_TIME,
                        StatutOffre.SOUMISE, StatutOffre.BROUILLON, reason)),
                historySnapshots(offer));
    }

    @Test
    void eachRefusalKeepsItsOwnReasonAfterTutorResubmits() {
        Offre offer = submittedOffer();
        User firstManager = manager();
        String firstReason = "Premier motif.";
        String secondReason = "Second motif.";
        Instant secondActionTime = ACTION_TIME.plusSeconds(60);

        offer.refuser(firstManager, ACTION_TIME, firstReason);
        assertEquals(StatutOffre.BROUILLON, offer.getStatut());
        assertEquals(firstReason, offer.getMotifRefus());

        offer.soumettre(tutor(), secondActionTime);
        assertEquals(StatutOffre.SOUMISE, offer.getStatut());
        assertNull(offer.getMotifRefus());

        offer.refuser(firstManager, secondActionTime.plusSeconds(60), secondReason);

        assertEquals(StatutOffre.BROUILLON, offer.getStatut());
        assertEquals(secondReason, offer.getMotifRefus());
        assertEquals(List.of(
                        new HistorySnapshot(tutor().getLogin(), ACTION_TIME.minusSeconds(60),
                                StatutOffre.BROUILLON, StatutOffre.SOUMISE, null),
                        new HistorySnapshot(firstManager.getLogin(), ACTION_TIME,
                                StatutOffre.SOUMISE, StatutOffre.BROUILLON, firstReason),
                        new HistorySnapshot(tutor().getLogin(), secondActionTime,
                                StatutOffre.BROUILLON, StatutOffre.SOUMISE, null),
                        new HistorySnapshot(firstManager.getLogin(), secondActionTime.plusSeconds(60),
                                StatutOffre.SOUMISE, StatutOffre.BROUILLON, secondReason)),
                historySnapshots(offer));
    }

    @Test
    void draftOfferCannotBeRejectedAndRejectionDoesNotAddHistory() {
        Offre offer = draftOffer();

        assertThrows(IllegalStateException.class,
                () -> offer.refuser(manager(), ACTION_TIME, "Motif."));

        assertEquals(StatutOffre.BROUILLON, offer.getStatut());
        assertNull(offer.getMotifRefus());
        assertEquals(0, offer.getHistoriqueStatuts().size());
    }

    private List<HistorySnapshot> historySnapshots(Offre offer) {
        return offer.getHistoriqueStatuts().stream()
                .map(history -> new HistorySnapshot(history.getAuteur().getLogin(), history.getDateHeure(),
                        history.getAncienStatut(), history.getNouveauStatut(), history.getMotifRefus()))
                .toList();
    }

    private Offre submittedOffer() {
        Offre offer = draftOffer();
        offer.soumettre(tutor(), ACTION_TIME.minusSeconds(60));
        return offer;
    }

    private Offre draftOffer() {
        return new Offre(tutor(), new Entreprise("ALPHA", "Entreprise Alpha"),
                new Filiere("INFO", "Informatique"),
                new OffreDetails("Stage réseau", "Description de test", 12, "Rabat", 2));
    }

    private User tutor() {
        return new User("tuteur-alpha", "encoded-test-value", UserRole.TUTEUR,
                null, new Entreprise("ALPHA", "Entreprise Alpha"));
    }

    private User manager() {
        return new User("responsable-info", "encoded-test-value", UserRole.RESPONSABLE,
                new Filiere("INFO", "Informatique"), null);
    }

    private record HistorySnapshot(String author, Instant at, StatutOffre oldStatus,
                                   StatutOffre newStatus, String reason) {
    }
}
