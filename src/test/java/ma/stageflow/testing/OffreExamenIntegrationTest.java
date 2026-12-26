package ma.stageflow.testing;

import ma.stageflow.application.command.OffreCommand;
import ma.stageflow.application.service.OffreExamenService;
import ma.stageflow.application.service.OffreService;
import ma.stageflow.domain.offer.Offre;
import ma.stageflow.domain.offer.StatutOffre;
import ma.stageflow.domain.statushistory.HistoriqueStatut;
import ma.stageflow.domain.user.User;
import ma.stageflow.persistence.repository.OffreRepository;
import ma.stageflow.persistence.repository.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Database integration coverage for US-03 CA01 to CA05 using H2 and real services. */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class OffreExamenIntegrationTest {
    @Autowired
    private OffreExamenService managerOffers;

    @Autowired
    private OffreService tutorOffers;

    @Autowired
    private OffreRepository offers;

    @Autowired
    private UserRepository users;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void ca01ListIsFilteredInDatabaseByPersistedManagerProgramAndSubmittedStatus() {
        Authentication tutor = actor("tuteur-alpha", "ROLE_TUTEUR");
        Offre infoSubmitted = submittedOffer(tutor, "INFO");
        Offre networksSubmitted = submittedOffer(tutor, "RESEAUX");
        Offre infoDraft = createOffer(tutor, "INFO");
        Offre infoPublished = submittedOffer(tutor, "INFO");
        managerOffers.publier(actor("responsable-info", "ROLE_RESPONSABLE"), infoPublished.getId());

        List<UUID> listedIds = managerOffers.listerOffresSoumises(
                        actor("responsable-info", "ROLE_RESPONSABLE")).stream()
                .map(Offre::getId)
                .toList();

        assertTrue(listedIds.contains(infoSubmitted.getId()));
        assertFalse(listedIds.contains(networksSubmitted.getId()));
        assertFalse(listedIds.contains(infoDraft.getId()));
        assertFalse(listedIds.contains(infoPublished.getId()));
    }

    @Test
    void ca03PublicationPersistsStatusAuthorTimeAndHistory() {
        Offre submitted = submittedOffer(actor("tuteur-alpha", "ROLE_TUTEUR"), "INFO");
        User manager = users.findByLogin("responsable-info").orElseThrow();

        managerOffers.publier(actor("responsable-info", "ROLE_RESPONSABLE"), submitted.getId());
        Offre persisted = reload(submitted.getId());

        assertEquals(StatutOffre.PUBLIEE, persisted.getStatut());
        assertEquals(2, persisted.getHistoriqueStatuts().size());
        HistoriqueStatut publication = persisted.getHistoriqueStatuts().getLast();
        assertEquals(manager.getId(), publication.getAuteur().getId());
        assertTrue(publication.getDateHeure().isBefore(Instant.now().plusSeconds(1)));
        assertEquals(StatutOffre.SOUMISE, publication.getAncienStatut());
        assertEquals(StatutOffre.PUBLIEE, publication.getNouveauStatut());
    }

    @Test
    void ca02RefusalPersistsReasonAtTheMaximumLength() {
        Offre submitted = submittedOffer(actor("tuteur-alpha", "ROLE_TUTEUR"), "INFO");
        String reason = "R".repeat(1000);

        managerOffers.refuser(actor("responsable-info", "ROLE_RESPONSABLE"), submitted.getId(), reason);
        Offre persisted = reload(submitted.getId());

        assertEquals(StatutOffre.BROUILLON, persisted.getStatut());
        assertEquals(reason, persisted.getMotifRefus());
        assertEquals(reason, persisted.getHistoriqueStatuts().getLast().getMotifRefus());
        assertEquals(StatutOffre.SOUMISE, persisted.getHistoriqueStatuts().getLast().getAncienStatut());
        assertEquals(StatutOffre.BROUILLON, persisted.getHistoriqueStatuts().getLast().getNouveauStatut());
    }

    @Test
    void ca02NullRefusalReasonLeavesDatabaseStateUnchanged() {
        assertInvalidReasonDoesNotMutate(null);
    }

    @Test
    void ca02EmptyRefusalReasonLeavesDatabaseStateUnchanged() {
        assertInvalidReasonDoesNotMutate("");
    }

    @Test
    void ca02WhitespaceOnlyRefusalReasonLeavesDatabaseStateUnchanged() {
        assertInvalidReasonDoesNotMutate(" \t  ");
    }

    @Test
    void ca02OneThousandAndOneCharacterRefusalReasonLeavesDatabaseStateUnchanged() {
        assertInvalidReasonDoesNotMutate("R".repeat(1001));
    }

    @Test
    void ca04ForeignManagerCannotPublishAndDatabaseStateIsUnchanged() {
        Offre submitted = submittedOffer(actor("tuteur-alpha", "ROLE_TUTEUR"), "INFO");
        OfferSnapshot before = snapshot(reload(submitted.getId()));

        assertThrows(AccessDeniedException.class,
                () -> managerOffers.publier(actor("responsable-reseaux", "ROLE_RESPONSABLE"),
                        submitted.getId()));

        assertEquals(before, snapshot(reload(submitted.getId())));
    }

    @Test
    void ca04ForeignManagerCannotRefuseAndDatabaseStateIsUnchanged() {
        Offre submitted = submittedOffer(actor("tuteur-alpha", "ROLE_TUTEUR"), "INFO");
        OfferSnapshot before = snapshot(reload(submitted.getId()));

        assertThrows(AccessDeniedException.class,
                () -> managerOffers.refuser(actor("responsable-reseaux", "ROLE_RESPONSABLE"),
                        submitted.getId(), "Motif d'une autre filière."));

        assertEquals(before, snapshot(reload(submitted.getId())));
    }

    @Test
    void ca05ResubmissionClearsCurrentReasonAndKeepsEveryHistoricalRefusalReason() {
        Authentication tutor = actor("tuteur-alpha", "ROLE_TUTEUR");
        Authentication manager = actor("responsable-info", "ROLE_RESPONSABLE");
        Offre submitted = submittedOffer(tutor, "INFO");
        String firstReason = "Premier refus.";
        String secondReason = "Second refus après modification.";

        managerOffers.refuser(manager, submitted.getId(), firstReason);
        assertEquals(firstReason, reload(submitted.getId()).getMotifRefus());
        tutorOffers.modifierBrouillon(tutor, submitted.getId(), command("Titre après refus", "INFO"));
        tutorOffers.soumettreBrouillon(tutor, submitted.getId());
        Offre resubmitted = reload(submitted.getId());
        assertEquals(StatutOffre.SOUMISE, resubmitted.getStatut());
        assertNull(resubmitted.getMotifRefus());
        assertEquals(firstReason, resubmitted.getHistoriqueStatuts().get(1).getMotifRefus());

        managerOffers.refuser(manager, submitted.getId(), secondReason);
        Offre refusedAgain = reload(submitted.getId());

        assertEquals(StatutOffre.BROUILLON, refusedAgain.getStatut());
        assertEquals(secondReason, refusedAgain.getMotifRefus());
        assertEquals(firstReason, refusedAgain.getHistoriqueStatuts().get(1).getMotifRefus());
        assertEquals(secondReason, refusedAgain.getHistoriqueStatuts().getLast().getMotifRefus());
        assertEquals(4, refusedAgain.getHistoriqueStatuts().size());
    }

    @Test
    void ca05CompleteHistoryPersistsAllThreeTransitionsAfterFlushAndClear() {
        Authentication tutor = actor("tuteur-alpha", "ROLE_TUTEUR");
        Authentication manager = actor("responsable-info", "ROLE_RESPONSABLE");
        String refusalReason = "Compétences attendues à préciser.";
        Instant scenarioStartedAt = Instant.now();

        Offre draft = createOffer(tutor, "INFO");
        UUID offerId = draft.getId();
        tutorOffers.soumettreBrouillon(tutor, offerId);
        managerOffers.refuser(manager, offerId, refusalReason);
        tutorOffers.modifierBrouillon(tutor, offerId, command("Offre corrigée après refus", "INFO"));
        tutorOffers.soumettreBrouillon(tutor, offerId);
        Instant scenarioFinishedAt = Instant.now();

        entityManager.flush();
        entityManager.clear();
        Offre persisted = reload(offerId);

        assertEquals(StatutOffre.SOUMISE, persisted.getStatut());
        assertNull(persisted.getMotifRefus());
        assertEquals(3, persisted.getHistoriqueStatuts().size());

        List<HistoriqueStatut> reloadedHistory = persisted.getHistoriqueStatuts();
        for (HistoriqueStatut event : reloadedHistory) {
            assertNotNull(event.getDateHeure(), "Chaque événement doit avoir une date.");
        }
        List<HistoriqueStatut> history = reloadedHistory.stream()
                .sorted(Comparator.comparing(HistoriqueStatut::getDateHeure))
                .toList();
        assertEquals(List.of(StatutOffre.BROUILLON, StatutOffre.SOUMISE, StatutOffre.BROUILLON),
                history.stream().map(HistoriqueStatut::getAncienStatut).toList());
        assertEquals(List.of(StatutOffre.SOUMISE, StatutOffre.BROUILLON, StatutOffre.SOUMISE),
                history.stream().map(HistoriqueStatut::getNouveauStatut).toList());
        assertEquals(List.of("tuteur-alpha", "responsable-info", "tuteur-alpha"),
                history.stream().map(event -> event.getAuteur().getLogin()).toList());
        assertNull(history.get(0).getMotifRefus());
        assertEquals(refusalReason, history.get(1).getMotifRefus());
        assertNull(history.get(2).getMotifRefus());

        for (HistoriqueStatut event : history) {
            assertFalse(event.getDateHeure().isBefore(scenarioStartedAt),
                    "La date de l'événement doit être dans l'intervalle du scénario.");
            assertFalse(event.getDateHeure().isAfter(scenarioFinishedAt),
                    "La date de l'événement doit être dans l'intervalle du scénario.");
        }
        assertTrue(history.get(0).getDateHeure().isBefore(history.get(1).getDateHeure()),
                "La soumission initiale doit précéder le refus.");
        assertTrue(history.get(1).getDateHeure().isBefore(history.get(2).getDateHeure()),
                "Le refus doit précéder la nouvelle soumission.");
    }

    private void assertInvalidReasonDoesNotMutate(String reason) {
        Offre submitted = submittedOffer(actor("tuteur-alpha", "ROLE_TUTEUR"), "INFO");
        OfferSnapshot before = snapshot(reload(submitted.getId()));

        assertThrows(IllegalArgumentException.class,
                () -> managerOffers.refuser(actor("responsable-info", "ROLE_RESPONSABLE"),
                        submitted.getId(), reason));

        assertEquals(before, snapshot(reload(submitted.getId())));
    }

    private Offre submittedOffer(Authentication tutor, String programId) {
        Offre offer = createOffer(tutor, programId);
        return tutorOffers.soumettreBrouillon(tutor, offer.getId());
    }

    private Offre createOffer(Authentication tutor, String programId) {
        String title = "Offre US03 " + UUID.randomUUID();
        return tutorOffers.creerOffre(tutor, command(title, programId));
    }

    private OffreCommand command(String title, String programId) {
        return new OffreCommand(title, "Description d'intégration", programId, 12, "Rabat", 2);
    }

    private Offre reload(UUID id) {
        return offers.findById(id).orElseThrow();
    }

    private OfferSnapshot snapshot(Offre offer) {
        return new OfferSnapshot(offer.getTitre(), offer.getDescription(), offer.getStatut(),
                offer.getMotifRefus(), offer.getHistoriqueStatuts().stream()
                        .map(history -> new HistorySnapshot(history.getAuteur().getLogin(),
                                history.getDateHeure(), history.getAncienStatut(),
                                history.getNouveauStatut(), history.getMotifRefus()))
                        .toList());
    }

    private Authentication actor(String login, String role) {
        return UsernamePasswordAuthenticationToken.authenticated(login, "not-used", List.of(() -> role));
    }

    private record HistorySnapshot(String author, Instant at, StatutOffre oldStatus,
                                   StatutOffre newStatus, String reason) {
    }

    private record OfferSnapshot(String title, String description, StatutOffre status,
                                 String currentReason, List<HistorySnapshot> history) {
    }
}
