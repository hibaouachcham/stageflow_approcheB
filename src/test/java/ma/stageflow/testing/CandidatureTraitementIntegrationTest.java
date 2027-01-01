package ma.stageflow.testing;

import ma.stageflow.application.command.OffreCommand;
import ma.stageflow.application.service.CandidatureService;
import ma.stageflow.application.service.CandidatureTraitementService;
import ma.stageflow.application.service.OffreExamenService;
import ma.stageflow.application.service.OffreService;
import ma.stageflow.domain.candidature.Candidature;
import ma.stageflow.domain.candidature.StatutCandidature;
import ma.stageflow.domain.offer.Offre;
import ma.stageflow.persistence.repository.CandidatureRepository;
import ma.stageflow.persistence.repository.OffreRepository;
import ma.stageflow.persistence.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Integration coverage for US-06 CA01 to CA04 using a dedicated H2 database. */
@SpringBootTest(properties =
        "spring.datasource.url=jdbc:h2:mem:stageflow_candidature_traitement_integration;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE")
@ActiveProfiles("test")
@Transactional
class CandidatureTraitementIntegrationTest {
    private final CandidatureTraitementService traitement;
    private final CandidatureService depot;
    private final OffreService offresTuteur;
    private final OffreExamenService offresResponsable;
    private final CandidatureRepository candidatures;
    private final OffreRepository offres;
    private final UserRepository utilisateurs;
    private final JdbcTemplate jdbc;
    private final EntityManager entityManager;

    @Autowired
    CandidatureTraitementIntegrationTest(CandidatureTraitementService traitement, CandidatureService depot,
                                         OffreService offresTuteur, OffreExamenService offresResponsable,
                                         CandidatureRepository candidatures, OffreRepository offres,
                                         UserRepository utilisateurs, JdbcTemplate jdbc,
                                         EntityManager entityManager) {
        this.traitement = traitement;
        this.depot = depot;
        this.offresTuteur = offresTuteur;
        this.offresResponsable = offresResponsable;
        this.candidatures = candidatures;
        this.offres = offres;
        this.utilisateurs = utilisateurs;
        this.jdbc = jdbc;
        this.entityManager = entityManager;
    }

    @Test
    void tutorListsOnlyApplicationsForTheirCompany() {
        Candidature alpha = createApplication("tuteur-alpha", "INFO");
        Candidature beta = createApplication("tuteur-beta", "RESEAUX");

        List<Candidature> visible = traitement.listerCandidatures(actor("tuteur-alpha"));

        assertTrue(visible.stream().anyMatch(application -> application.getId().equals(alpha.getId())));
        assertFalse(visible.stream().anyMatch(application -> application.getId().equals(beta.getId())));
    }

    @Test
    void twoTransitionsPersistTwoCompleteHistoryRowsInSameTransaction() {
        Candidature application = createApplication("tuteur-alpha", "INFO");
        Authentication tutor = actor("tuteur-alpha");

        traitement.traiter(tutor, application.getId(), StatutCandidature.EN_ETUDE);
        traitement.traiter(tutor, application.getId(), StatutCandidature.RETENUE);

        assertEquals(StatutCandidature.RETENUE,
                candidatures.findById(application.getId()).orElseThrow().getStatut());
        List<HistoryRow> history = history(application.getId());
        assertEquals(2, history.size());
        assertEquals("tuteur-alpha", history.get(0).author());
        assertNotNull(history.get(0).date());
        assertEquals("SOUMISE", history.get(0).oldStatus());
        assertEquals("EN_ETUDE", history.get(0).newStatus());
        assertEquals("tuteur-alpha", history.get(1).author());
        assertNotNull(history.get(1).date());
        assertEquals("EN_ETUDE", history.get(1).oldStatus());
        assertEquals("RETENUE", history.get(1).newStatus());
    }

    @Test
    void rejectsAllInvalidStatesAndOutOfScopeAccessWithoutChangingStatusOrHistory() {
        Authentication alphaTutor = actor("tuteur-alpha");
        Candidature submitted = createApplication("tuteur-alpha", "INFO");
        UUID submittedId = submitted.getId();
        long submittedHistory = historyCount(submitted.getId());
        assertThrows(IllegalArgumentException.class,
                () -> traitement.traiter(alphaTutor, submittedId, StatutCandidature.RETENUE));
        assertThrows(IllegalArgumentException.class,
                () -> traitement.traiter(alphaTutor, submittedId, StatutCandidature.REFUSEE));
        assertUnchanged(submitted, StatutCandidature.SOUMISE, submittedHistory);

        Candidature inReview = createApplication("tuteur-alpha", "INFO");
        UUID inReviewId = inReview.getId();
        traitement.traiter(alphaTutor, inReviewId, StatutCandidature.EN_ETUDE);
        long inReviewHistory = historyCount(inReview.getId());
        assertThrows(IllegalArgumentException.class,
                () -> traitement.traiter(alphaTutor, inReviewId, StatutCandidature.SOUMISE));
        assertUnchanged(inReview, StatutCandidature.EN_ETUDE, inReviewHistory);

        Candidature retained = createApplication("tuteur-alpha", "INFO");
        UUID retainedId = retained.getId();
        flushAndClearPersistenceContext();
        jdbc.update("update candidatures set statut = 'RETENUE' where id = ?", retained.getId());
        long retainedHistory = historyCount(retained.getId());
        assertThrows(IllegalArgumentException.class,
                () -> traitement.traiter(alphaTutor, retainedId, StatutCandidature.EN_ETUDE));
        assertUnchanged(retained, StatutCandidature.RETENUE, retainedHistory);

        Candidature refused = createApplication("tuteur-alpha", "INFO");
        UUID refusedId = refused.getId();
        flushAndClearPersistenceContext();
        jdbc.update("update candidatures set statut = 'REFUSEE' where id = ?", refused.getId());
        long refusedHistory = historyCount(refused.getId());
        assertThrows(IllegalArgumentException.class,
                () -> traitement.traiter(alphaTutor, refusedId, StatutCandidature.EN_ETUDE));
        assertUnchanged(refused, StatutCandidature.REFUSEE, refusedHistory);

        Candidature withdrawn = createApplication("tuteur-alpha", "INFO");
        UUID withdrawnId = withdrawn.getId();
        flushAndClearPersistenceContext();
        jdbc.update("update candidatures set statut = 'RETIREE' where id = ?", withdrawn.getId());
        long withdrawnHistory = historyCount(withdrawn.getId());
        assertThrows(IllegalArgumentException.class,
                () -> traitement.traiter(alphaTutor, withdrawnId, StatutCandidature.EN_ETUDE));
        assertUnchanged(withdrawn, StatutCandidature.RETIREE, withdrawnHistory);

        Candidature anonymousTarget = createApplication("tuteur-alpha", "INFO");
        UUID anonymousTargetId = anonymousTarget.getId();
        long anonymousHistory = historyCount(anonymousTarget.getId());
        Authentication anonymous = UsernamePasswordAuthenticationToken.unauthenticated("anonymous", "");
        assertThrows(AccessDeniedException.class,
                () -> traitement.traiter(anonymous, anonymousTargetId, StatutCandidature.EN_ETUDE));
        assertUnchanged(anonymousTarget, StatutCandidature.SOUMISE, anonymousHistory);

        Candidature beta = createApplication("tuteur-beta", "RESEAUX");
        UUID betaId = beta.getId();
        long betaHistory = historyCount(beta.getId());
        assertThrows(RuntimeException.class,
                () -> traitement.traiter(alphaTutor, betaId, StatutCandidature.EN_ETUDE));
        assertUnchanged(beta, StatutCandidature.SOUMISE, betaHistory);

        UUID missing = UUID.randomUUID();
        long totalBeforeMissing = historyCountAll();
        assertThrows(RuntimeException.class,
                () -> traitement.traiter(alphaTutor, missing, StatutCandidature.EN_ETUDE));
        assertEquals(totalBeforeMissing, historyCountAll());
    }

    private Candidature createApplication(String tutorLogin, String program) {
        String suffix = UUID.randomUUID().toString();
        Offre offer = offresTuteur.creerOffre(actor(tutorLogin),
                new OffreCommand("US06 " + suffix, "Description " + suffix, program, 12, "Rabat", 1));
        offresTuteur.soumettreBrouillon(actor(tutorLogin), offer.getId());
        offresResponsable.publier(actor("RESEAUX".equals(program) ? "responsable-reseaux" : "responsable-info"),
                offer.getId());
        Offre persisted = offres.findById(offer.getId()).orElseThrow();
        return depot.candidater(utilisateurs.findByLogin("etudiant-" + program.toLowerCase()).orElseThrow().getId(),
                persisted.getId(), "Lettre de motivation fictive " + suffix);
    }

    private void assertUnchanged(Candidature application, StatutCandidature expectedStatus, long expectedHistory) {
        assertEquals(expectedStatus, candidatures.findById(application.getId()).orElseThrow().getStatut());
        assertEquals(expectedHistory, historyCount(application.getId()));
    }

    private long historyCount(UUID applicationId) {
        flushAndClearPersistenceContext();
        return jdbc.queryForObject("select count(*) from historique_statuts_candidature where candidature_id = ?",
                Long.class, applicationId);
    }

    private long historyCountAll() {
        flushAndClearPersistenceContext();
        return jdbc.queryForObject("select count(*) from historique_statuts_candidature", Long.class);
    }

    private List<HistoryRow> history(UUID applicationId) {
        flushAndClearPersistenceContext();
        return jdbc.query("select auteur_id, date_heure, ancien_statut, nouveau_statut "
                        + "from historique_statuts_candidature where candidature_id = ? order by date_heure",
                (result, row) -> new HistoryRow(
                        utilisateurs.findById(UUID.fromString(result.getString("auteur_id"))).orElseThrow().getLogin(),
                        result.getTimestamp("date_heure").toInstant(), result.getString("ancien_statut"),
                        result.getString("nouveau_statut")), applicationId);
    }

    private void flushAndClearPersistenceContext() {
        entityManager.flush();
        entityManager.clear();
    }

    private Authentication actor(String login) {
        return UsernamePasswordAuthenticationToken.authenticated(login, "unused", List.of(() ->
                "ROLE_" + (login.startsWith("responsable") ? "RESPONSABLE" : "TUTEUR")));
    }

    private record HistoryRow(String author, java.time.Instant date, String oldStatus, String newStatus) {
    }
}
