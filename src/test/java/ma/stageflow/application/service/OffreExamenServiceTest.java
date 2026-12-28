package ma.stageflow.application.service;

import ma.stageflow.application.port.OffreWorkflowRepository;
import ma.stageflow.domain.entreprise.Entreprise;
import ma.stageflow.domain.filiere.Filiere;
import ma.stageflow.domain.offer.Offre;
import ma.stageflow.domain.offer.OffreDetails;
import ma.stageflow.domain.offer.StatutOffre;
import ma.stageflow.domain.user.User;
import ma.stageflow.domain.user.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Unit contracts for US-03 manager scope and offer decisions. */
class OffreExamenServiceTest {
    private static final UUID OFFER_ID = UUID.fromString("f76ce945-10e8-44be-9fbd-142f8278a301");
    private static final Instant SUBMITTED_AT = Instant.parse("2026-12-25T11:59:00Z");

    private OffreWorkflowRepository offers;
    private AccessScopeService accessScope;
    private OffreExamenService service;

    @BeforeEach
    void setUp() {
        offers = mock(OffreWorkflowRepository.class);
        accessScope = mock(AccessScopeService.class);
        service = new OffreExamenService(offers, accessScope);
    }

    @Test
    void submittedListUsesAuthenticatedManagersPersistedProgramInRepositoryQuery() {
        User persistedManager = manager("INFO");
        Offre submitted = submittedOffer();
        when(offers.findUserByLogin("responsable-info")).thenReturn(java.util.Optional.of(persistedManager));
        when(offers.findSubmittedOffersByProgramId("INFO")).thenReturn(List.of(submitted));

        List<Offre> result = service.listerOffresSoumises(actor("responsable-info"));

        assertEquals(List.of(submitted), result);
        verify(offers).findUserByLogin("responsable-info");
        verify(offers).findSubmittedOffersByProgramId("INFO");
    }

    @Test
    void publicationReusesManagerOfferScopeAndRecordsPublishedTransition() {
        Authentication managerActor = actor("responsable-info");
        User manager = manager("INFO");
        Offre offer = submittedOffer();
        when(offers.findUserByLogin("responsable-info")).thenReturn(java.util.Optional.of(manager));
        when(offers.findOfferById(OFFER_ID)).thenReturn(java.util.Optional.of(offer));

        Offre result = service.publier(managerActor, OFFER_ID);

        assertSame(offer, result);
        assertEquals(StatutOffre.PUBLIEE, offer.getStatut());
        assertEquals(2, offer.getHistoriqueStatuts().size());
        assertEquals(StatutOffre.PUBLIEE,
                offer.getHistoriqueStatuts().getLast().getNouveauStatut());

        ArgumentCaptor<Authentication> actorCaptor = ArgumentCaptor.forClass(Authentication.class);
        verify(accessScope).requireManagerOffer(actorCaptor.capture(), eq(OFFER_ID.toString()));
        Authentication scopedActor = actorCaptor.getValue();
        assertEquals("responsable-info", scopedActor.getName());
        assertTrue(scopedActor.isAuthenticated());
        assertTrue(scopedActor.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_RESPONSABLE".equals(authority.getAuthority())));
    }

    @Test
    void foreignManagerCannotPublishAndOfferRemainsUnchanged() {
        Offre offer = submittedOffer();
        OfferSnapshot before = snapshot(offer);
        Authentication foreignManager = actor("responsable-reseaux");
        when(offers.findUserByLogin("responsable-reseaux"))
                .thenReturn(java.util.Optional.of(manager("responsable-reseaux", "RESEAUX")));
        when(offers.findOfferById(OFFER_ID)).thenReturn(java.util.Optional.of(offer));
        org.mockito.Mockito.doThrow(new AccessDeniedException("Accès refusé."))
                .when(accessScope).requireManagerOffer(foreignManager, OFFER_ID.toString());

        assertThrows(AccessDeniedException.class, () -> service.publier(foreignManager, OFFER_ID));

        assertEquals(before, snapshot(offer));
        verify(offers, never()).saveOffer(offer);
    }

    @Test
    void nullRefusalReasonIsRejectedWithoutMutation() {
        assertInvalidReason(null);
    }

    @Test
    void emptyRefusalReasonIsRejectedWithoutMutation() {
        assertInvalidReason("");
    }

    @Test
    void whitespaceOnlyRefusalReasonIsRejectedWithoutMutation() {
        assertInvalidReason(" \t  ");
    }

    @Test
    void refusalAcceptsExactlyOneThousandCharacters() {
        Offre offer = submittedOffer();
        User manager = manager("INFO");
        String reason = "R".repeat(1000);
        when(offers.findUserByLogin("responsable-info")).thenReturn(java.util.Optional.of(manager));
        when(offers.findOfferById(OFFER_ID)).thenReturn(java.util.Optional.of(offer));

        service.refuser(actor("responsable-info"), OFFER_ID, reason);

        assertEquals(StatutOffre.BROUILLON, offer.getStatut());
        assertEquals(reason, offer.getMotifRefus());
        assertEquals(reason, offer.getHistoriqueStatuts().getLast().getMotifRefus());
    }

    @Test
    void refusalRejectsOneThousandAndOneCharactersWithoutMutation() {
        assertInvalidReason("R".repeat(1001));
    }

    @Test
    void foreignManagerCannotRefuseAndOfferRemainsUnchanged() {
        Offre offer = submittedOffer();
        OfferSnapshot before = snapshot(offer);
        Authentication foreignManager = actor("responsable-reseaux");
        when(offers.findUserByLogin("responsable-reseaux"))
                .thenReturn(java.util.Optional.of(manager("responsable-reseaux", "RESEAUX")));
        when(offers.findOfferById(OFFER_ID)).thenReturn(java.util.Optional.of(offer));
        org.mockito.Mockito.doThrow(new AccessDeniedException("Accès refusé."))
                .when(accessScope).requireManagerOffer(foreignManager, OFFER_ID.toString());

        assertThrows(AccessDeniedException.class,
                () -> service.refuser(foreignManager, OFFER_ID, "Motif non autorisé."));

        assertEquals(before, snapshot(offer));
        verify(offers, never()).saveOffer(offer);
    }

    @ParameterizedTest(name = "invalid actor {index}: denied")
    @MethodSource("invalidActors")
    void invalidActorIsRejectedBeforeAnyDependencyCall(Authentication invalidActor) {
        assertThrows(AccessDeniedException.class,
                () -> service.listerOffresSoumises(invalidActor));

        verifyNoInteractions(offers, accessScope);
    }

    private static Stream<Arguments> invalidActors() {
        Authentication unauthenticated =
                new UsernamePasswordAuthenticationToken("responsable-info", "not-used");

        Authentication authenticatedWithoutName = mock(Authentication.class);
        when(authenticatedWithoutName.isAuthenticated()).thenReturn(true);
        when(authenticatedWithoutName.getName()).thenReturn(null);

        return Stream.of(
                Arguments.of((Object) null),
                Arguments.of(unauthenticated),
                Arguments.of(authenticatedWithoutName)
        );
    }

    @Test
    void persistedNonManagerCannotListSubmittedOffers() {
        Authentication tutorActor = UsernamePasswordAuthenticationToken.authenticated(
                "tuteur-alpha", "not-used", List.of(() -> "ROLE_TUTEUR"));
        when(offers.findUserByLogin("tuteur-alpha"))
                .thenReturn(java.util.Optional.of(tutor()));

        assertThrows(AccessDeniedException.class,
                () -> service.listerOffresSoumises(tutorActor));

        verify(offers).findUserByLogin("tuteur-alpha");
        verify(offers, never()).findSubmittedOffersByProgramId(anyString());
        verify(offers, never()).findOfferById(any(UUID.class));
        verify(offers, never()).saveOffer(any(Offre.class));
        verifyNoInteractions(accessScope);
    }

    @Test
    void managerWithoutProgramCannotListSubmittedOffers() {
        String login = "responsable-sans-filiere";
        Authentication managerActor = actor(login);
        User managerWithoutProgram = new User(
                login, "encoded-test-value", UserRole.RESPONSABLE, null, null);
        when(offers.findUserByLogin(login))
                .thenReturn(java.util.Optional.of(managerWithoutProgram));

        assertThrows(AccessDeniedException.class,
                () -> service.listerOffresSoumises(managerActor));

        verify(offers).findUserByLogin(login);
        verify(offers, never()).findSubmittedOffersByProgramId(anyString());
        verify(offers, never()).findOfferById(any(UUID.class));
        verify(offers, never()).saveOffer(any(Offre.class));
        verifyNoInteractions(accessScope);
    }

    private void assertInvalidReason(String reason) {
        Offre offer = submittedOffer();
        OfferSnapshot before = snapshot(offer);
        when(offers.findUserByLogin("responsable-info"))
                .thenReturn(java.util.Optional.of(manager("INFO")));
        when(offers.findOfferById(OFFER_ID)).thenReturn(java.util.Optional.of(offer));

        assertThrows(IllegalArgumentException.class,
                () -> service.refuser(actor("responsable-info"), OFFER_ID, reason));

        assertEquals(before, snapshot(offer));
        verify(offers, never()).saveOffer(offer);
    }

    private OfferSnapshot snapshot(Offre offer) {
        return new OfferSnapshot(offer.getStatut(), offer.getMotifRefus(),
                offer.getHistoriqueStatuts().stream().map(history -> new HistorySnapshot(
                        history.getAuteur().getLogin(), history.getDateHeure(), history.getAncienStatut(),
                        history.getNouveauStatut(), history.getMotifRefus())).toList());
    }

    private Offre submittedOffer() {
        Offre offer = new Offre(tutor(), new Entreprise("ALPHA", "Entreprise Alpha"),
                new Filiere("INFO", "Informatique"),
                new OffreDetails("Stage réseau", "Description", 12, "Rabat", 2));
        offer.soumettre(tutor(), SUBMITTED_AT);
        return offer;
    }

    private User manager(String programId) {
        return manager("responsable-info", programId);
    }

    private User manager(String login, String programId) {
        return new User(login, "encoded-test-value", UserRole.RESPONSABLE,
                new Filiere(programId, programId), null);
    }

    private User tutor() {
        return new User("tuteur-alpha", "encoded-test-value", UserRole.TUTEUR,
                null, new Entreprise("ALPHA", "Entreprise Alpha"));
    }

    private Authentication actor(String login) {
        return UsernamePasswordAuthenticationToken.authenticated(login, "not-used",
                List.of(() -> "ROLE_RESPONSABLE"));
    }

    private record HistorySnapshot(String author, Instant at, StatutOffre oldStatus,
                                   StatutOffre newStatus, String reason) {
    }

    private record OfferSnapshot(StatutOffre status, String currentReason,
                                 List<HistorySnapshot> history) {
    }
}
