package ma.stageflow.application.service;

import ma.stageflow.application.port.OffreWorkflowRepository;
import ma.stageflow.domain.filiere.Filiere;
import ma.stageflow.domain.offer.Offre;
import ma.stageflow.domain.offer.OffreDetails;
import ma.stageflow.domain.user.User;
import ma.stageflow.domain.user.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Unit coverage for US-04 consultation scope and optional search filters. */
class OffreConsultationServiceTest {
    private OffreWorkflowRepository offers;
    private OffreConsultationService service;

    @BeforeEach
    void setUp() {
        offers = mock(OffreWorkflowRepository.class);
        service = new OffreConsultationService(offers);
    }

    @Test
    void ca01UsesProgramFromAuthenticatedStudentsPersistedAccount() {
        Authentication actor = studentActor("etudiant-info");
        User student = student("etudiant-info", "INFO");
        Offre expected = offer("Offre INFO");
        when(offers.findUserByLogin("etudiant-info")).thenReturn(Optional.of(student));
        when(offers.findPublishedOffersByProgramIdAndFilters("INFO", null, null))
                .thenReturn(List.of(expected));

        List<Offre> result = service.listerOffres(actor, null, null);

        assertEquals(List.of(expected), result);
        verify(offers).findUserByLogin("etudiant-info");
        verify(offers).findPublishedOffersByProgramIdAndFilters("INFO", null, null);
    }

    @Test
    void ca01DoesNotUseClientSuppliedProgramAsStudentScope() {
        Authentication actor = studentActor("etudiant-info");
        when(offers.findUserByLogin("etudiant-info")).thenReturn(Optional.of(student("etudiant-info", "INFO")));
        when(offers.findPublishedOffersByProgramIdAndFilters("INFO", null, null)).thenReturn(List.of());

        service.listerOffres(actor, null, null);

        verify(offers).findPublishedOffersByProgramIdAndFilters("INFO", null, null);
        verify(offers, never()).findPublishedOffersByProgramIdAndFilters("RESEAUX", null, null);
    }

    @Test
    void ca02TrimsAndPassesKeywordForTitleOrDescriptionSearch() {
        when(offers.findUserByLogin("etudiant-info")).thenReturn(Optional.of(student("etudiant-info", "INFO")));
        when(offers.findPublishedOffersByProgramIdAndFilters("INFO", "java", null)).thenReturn(List.of());

        service.listerOffres(studentActor("etudiant-info"), "  java  ", null);

        verify(offers).findPublishedOffersByProgramIdAndFilters("INFO", "java", null);
    }

    @Test
    void ca02IgnoresNullEmptyAndWhitespaceOnlyKeyword() {
        when(offers.findUserByLogin("etudiant-info")).thenReturn(Optional.of(student("etudiant-info", "INFO")));
        when(offers.findPublishedOffersByProgramIdAndFilters("INFO", null, null)).thenReturn(List.of());

        service.listerOffres(studentActor("etudiant-info"), "   \t ", null);

        verify(offers).findPublishedOffersByProgramIdAndFilters("INFO", null, null);
    }

    @Test
    void ca03TrimsAndPassesLocationFilter() {
        when(offers.findUserByLogin("etudiant-info")).thenReturn(Optional.of(student("etudiant-info", "INFO")));
        when(offers.findPublishedOffersByProgramIdAndFilters("INFO", null, "Rabat"))
                .thenReturn(List.of());

        service.listerOffres(studentActor("etudiant-info"), null, "  Rabat  ");

        verify(offers).findPublishedOffersByProgramIdAndFilters("INFO", null, "Rabat");
    }

    @Test
    void ca03IgnoresNullEmptyAndWhitespaceOnlyLocation() {
        when(offers.findUserByLogin("etudiant-info")).thenReturn(Optional.of(student("etudiant-info", "INFO")));
        when(offers.findPublishedOffersByProgramIdAndFilters("INFO", null, null)).thenReturn(List.of());

        service.listerOffres(studentActor("etudiant-info"), null, " \t ");

        verify(offers).findPublishedOffersByProgramIdAndFilters("INFO", null, null);
    }

    @ParameterizedTest
    @MethodSource("invalidActors")
    void ca04RejectsMissingOrUnauthenticatedActorBeforeLoadingAccount(Authentication invalidActor) {
        assertThrows(AccessDeniedException.class,
                () -> service.listerOffres(invalidActor, null, null));

        verifyNoInteractions(offers);
    }

    private static Stream<Authentication> invalidActors() {
        Authentication unauthenticated = new UsernamePasswordAuthenticationToken("etudiant-info", "unused");
        Authentication authenticatedWithoutName = mock(Authentication.class);
        when(authenticatedWithoutName.isAuthenticated()).thenReturn(true);
        when(authenticatedWithoutName.getName()).thenReturn(null);
        return Stream.of(null, unauthenticated, authenticatedWithoutName);
    }

    @Test
    void ca04RejectsPersistedAccountWithDifferentRole() {
        when(offers.findUserByLogin("tuteur-alpha"))
                .thenReturn(Optional.of(new User("tuteur-alpha", "encoded", UserRole.TUTEUR,
                        null, null)));
        Authentication actor = studentActor("tuteur-alpha");

        assertThrows(AccessDeniedException.class,
                () -> service.listerOffres(actor, null, null));

        verify(offers).findUserByLogin("tuteur-alpha");
        verify(offers, never()).findPublishedOffersByProgramIdAndFilters("INFO", null, null);
    }

    @Test
    void ca04RejectsMissingStudentAccount() {
        when(offers.findUserByLogin("etudiant-absent")).thenReturn(Optional.empty());
        Authentication actor = studentActor("etudiant-absent");

        assertThrows(AccessDeniedException.class,
                () -> service.listerOffres(actor, null, null));

        verify(offers, never()).findPublishedOffersByProgramIdAndFilters("INFO", null, null);
    }

    @Test
    void ca04RejectsStudentWithoutProgram() {
        when(offers.findUserByLogin("etudiant-sans-filiere"))
                .thenReturn(Optional.of(new User("etudiant-sans-filiere", "encoded",
                        UserRole.ETUDIANT, null, null)));
        Authentication actor = studentActor("etudiant-sans-filiere");

        assertThrows(AccessDeniedException.class,
                () -> service.listerOffres(actor, null, null));

        verify(offers, never()).findPublishedOffersByProgramIdAndFilters("INFO", null, null);
    }

    private Authentication studentActor(String login) {
        return UsernamePasswordAuthenticationToken.authenticated(login, "unused",
                List.of(() -> "ROLE_ETUDIANT"));
    }

    private User student(String login, String programId) {
        return new User(login, "encoded", UserRole.ETUDIANT,
                new Filiere(programId, programId), null);
    }

    private Offre offer(String title) {
        User tutor = new User("tuteur-alpha", "encoded", UserRole.TUTEUR, null, null);
        return new Offre(tutor, null, new Filiere("INFO", "Informatique"),
                new OffreDetails(title, "Description", 12, "Rabat", 1));
    }
}
