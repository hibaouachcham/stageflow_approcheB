package ma.stageflow.testing;

import ma.stageflow.application.command.OffreCommand;
import ma.stageflow.application.service.OffreService;
import ma.stageflow.domain.offer.Offre;
import ma.stageflow.domain.offer.StatutOffre;
import ma.stageflow.domain.user.User;
import ma.stageflow.persistence.repository.OffreRepository;
import ma.stageflow.persistence.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Persistence integration tests for US-02, using the real service and H2 repositories. */
@SpringBootTest
@ActiveProfiles("test")
class OffreWorkflowIntegrationTest {
    @Autowired
    private OffreService service;

    @Autowired
    private OffreRepository offers;

    @Autowired
    private UserRepository users;

    @Test
    void creationPersistsRequiredFieldsAndDraftStatus() {
        String title = unique("Création intégration");

        Offre persisted = service.creerOffre(actor("tuteur-alpha", "ROLE_TUTEUR"), command(title));
        Offre reloaded = offers.findById(persisted.getId()).orElseThrow();

        assertOfferFields(reloaded, title, "Description intégration", 12, "Rabat", 2);
        assertEquals(StatutOffre.BROUILLON, reloaded.getStatut());
        assertEquals("ALPHA", reloaded.getEntreprise().getIdentifiant());
    }

    @Test
    void modificationPersistsChangedValuesAndKeepsDraftStatus() {
        Authentication actor = actor("tuteur-alpha", "ROLE_TUTEUR");
        Offre created = service.creerOffre(actor, command(unique("Avant modification")));
        String changedTitle = unique("Après modification");
        OffreCommand changed = new OffreCommand(changedTitle, "Description modifiée", "INFO",
                16, "Salé", 3);

        service.modifierBrouillon(actor, created.getId(), changed);
        Offre reloaded = offers.findById(created.getId()).orElseThrow();

        assertOfferFields(reloaded, changedTitle, "Description modifiée", 16, "Salé", 3);
        assertEquals(StatutOffre.BROUILLON, reloaded.getStatut());
    }

    @Test
    void submissionPersistsSubmittedStatusAndCompleteHistory() {
        Authentication actor = actor("tuteur-alpha", "ROLE_TUTEUR");
        User persistedActor = users.findByLogin("tuteur-alpha").orElseThrow();
        Offre created = service.creerOffre(actor, command(unique("Soumission intégration")));

        service.soumettreBrouillon(actor, created.getId());
        Offre reloaded = offers.findById(created.getId()).orElseThrow();

        assertEquals(StatutOffre.SOUMISE, reloaded.getStatut());
        assertEquals(1, reloaded.getHistoriqueStatuts().size());
        var history = reloaded.getHistoriqueStatuts().getFirst();
        assertEquals(persistedActor.getId(), history.getAuteur().getId());
        assertTrue(history.getDateHeure().isBefore(Instant.now().plusSeconds(1)));
        assertEquals(StatutOffre.BROUILLON, history.getAncienStatut());
        assertEquals(StatutOffre.SOUMISE, history.getNouveauStatut());
    }

    @Test
    void tutorFromAnotherCompanyCannotChangeOrSubmitOfferAndNoDataChanges() {
        Authentication owner = actor("tuteur-alpha", "ROLE_TUTEUR");
        Offre created = service.creerOffre(owner, command(unique("Périmètre entreprise")));
        Offre before = offers.findById(created.getId()).orElseThrow();
        Authentication otherCompany = actor("tuteur-beta", "ROLE_TUTEUR");
        UUID offerId = created.getId();
        OffreCommand attemptedChange = command(unique("Altération"));

        assertThrows(AccessDeniedException.class,
                () -> service.modifierBrouillon(otherCompany, offerId, attemptedChange));
        assertThrows(AccessDeniedException.class,
                () -> service.soumettreBrouillon(otherCompany, offerId));

        Offre after = offers.findById(offerId).orElseThrow();
        assertEquals(before.getTitre(), after.getTitre());
        assertEquals(before.getDescription(), after.getDescription());
        assertEquals(before.getStatut(), after.getStatut());
        assertEquals(before.getHistoriqueStatuts().size(), after.getHistoriqueStatuts().size());
    }

    @Test
    void invalidCreationDoesNotPersistAnOffer() {
        long before = offers.count();
        OffreCommand invalid = new OffreCommand("", "Description invalide", "INFO", 12, "Rabat", 2);
        Authentication actor = actor("tuteur-alpha", "ROLE_TUTEUR");

        assertThrows(IllegalArgumentException.class,
                () -> service.creerOffre(actor, invalid));

        assertEquals(before, offers.count());
    }

    private void assertOfferFields(Offre offer, String title, String description,
                                   int duration, String location, int positions) {
        assertEquals(title, offer.getTitre());
        assertEquals(description, offer.getDescription());
        assertEquals("INFO", offer.getFiliereCiblee().getIdentifiant());
        assertEquals(duration, offer.getDureeSemaines());
        assertEquals(location, offer.getLieu());
        assertEquals(positions, offer.getNombrePostes());
    }

    private OffreCommand command(String title) {
        return new OffreCommand(title, "Description intégration", "INFO", 12, "Rabat", 2);
    }

    private Authentication actor(String login, String role) {
        return UsernamePasswordAuthenticationToken.authenticated(login, "not-used", List.of(() -> role));
    }

    private String unique(String prefix) {
        return prefix + " " + UUID.randomUUID();
    }
}
