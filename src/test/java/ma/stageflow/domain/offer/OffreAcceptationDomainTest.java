package ma.stageflow.domain.offer;

import ma.stageflow.domain.entreprise.Entreprise;
import ma.stageflow.domain.filiere.Filiere;
import ma.stageflow.domain.user.User;
import ma.stageflow.domain.user.UserRole;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OffreAcceptationDomainTest {
    private static final Instant NOW = Instant.parse("2026-12-31T12:00:00Z");

    @Test
    void ca04MovesPublishedOfferToForvueAndRecordsCompleteHistory() {
        User student = new User("etudiant-info", "encoded", UserRole.ETUDIANT,
                new Filiere("INFO", "Informatique"), null);
        Offre offer = publishedOffer();
        int historyCountBefore = offer.getHistoriqueStatuts().size();

        offer.pourvoir(student, NOW);

        assertEquals(StatutOffre.POURVUE, offer.getStatut());
        assertEquals(historyCountBefore + 1, offer.getHistoriqueStatuts().size());
        var history = offer.getHistoriqueStatuts().getLast();
        assertEquals(student, history.getAuteur());
        assertEquals(NOW, history.getDateHeure());
        assertEquals(StatutOffre.PUBLIEE, history.getAncienStatut());
        assertEquals(StatutOffre.POURVUE, history.getNouveauStatut());
    }

    @Test
    void ca04CannotMarkOfferForvueBeforeItIsPublished() {
        Offre draft = draftOffer();
        User student = new User("etudiant-info", "encoded", UserRole.ETUDIANT,
                new Filiere("INFO", "Informatique"), null);

        assertThrows(IllegalStateException.class, () -> draft.pourvoir(student, NOW));
        assertEquals(StatutOffre.BROUILLON, draft.getStatut());
        assertEquals(0, draft.getHistoriqueStatuts().size());
    }

    private Offre publishedOffer() {
        Offre offer = draftOffer();
        User manager = new User("responsable-info", "encoded", UserRole.RESPONSABLE,
                new Filiere("INFO", "Informatique"), null);
        offer.soumettre(manager, NOW.minusSeconds(2));
        offer.publier(manager, NOW.minusSeconds(1));
        return offer;
    }

    private Offre draftOffer() {
        Filiere program = new Filiere("INFO", "Informatique");
        Entreprise company = new Entreprise("ALPHA", "Entreprise Alpha");
        User tutor = new User("tuteur-alpha", "encoded", UserRole.TUTEUR, null, company);
        return new Offre(tutor, company, program,
                new OffreDetails("Offre de test", "Description de test", 12, "Rabat", 1));
    }
}
