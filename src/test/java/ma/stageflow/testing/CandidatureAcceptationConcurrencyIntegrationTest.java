package ma.stageflow.testing;

import ma.stageflow.application.command.OffreCommand;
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
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Concurrency check using only the existing Spring test stack and H2. */
@SpringBootTest(properties =
        "spring.datasource.url=jdbc:h2:mem:stageflow_candidature_acceptation_concurrency;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE")
@ActiveProfiles("test")
class CandidatureAcceptationConcurrencyIntegrationTest {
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

    @Autowired
    CandidatureAcceptationConcurrencyIntegrationTest(CandidatureAcceptationService acceptation,
            CandidatureService depot, CandidatureTraitementService traitement,
            OffreService tuteurOffres, OffreExamenService responsableOffres,
            CandidatureRepository candidatures, OffreRepository offres,
            UserRepository utilisateurs, FiliereRepository filieres, JdbcTemplate jdbc) {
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

    @Test
    void ca02AndCa04ConcurrentAcceptancesCannotAllocateTheSameLastPost() throws Exception {
        User firstStudent = student("etudiant-info");
        User secondStudent = createStudent();
        Offre offer = createPublishedOffer();
        Candidature first = createRetained(firstStudent, offer);
        Candidature second = createRetained(secondStudent, offer);
        long firstHistoryBefore = historyCount(first.getId());
        long secondHistoryBefore = historyCount(second.getId());

        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            Future<Boolean> firstResult = executor.submit(() -> attemptAcceptance(
                    actor(firstStudent.getLogin(), "ETUDIANT"), first.getId(), ready, start));
            Future<Boolean> secondResult = executor.submit(() -> attemptAcceptance(
                    actor(secondStudent.getLogin(), "ETUDIANT"), second.getId(), ready, start));

            assertTrue(ready.await(5, TimeUnit.SECONDS), "both transactions should reach the start barrier");
            start.countDown();
            boolean firstAccepted = firstResult.get(10, TimeUnit.SECONDS);
            boolean secondAccepted = secondResult.get(10, TimeUnit.SECONDS);

            assertEquals(1, (firstAccepted ? 1 : 0) + (secondAccepted ? 1 : 0));
            assertEquals(1L, attributedCount(offer.getId()));
            assertEquals(StatutOffre.POURVUE, offres.findById(offer.getId()).orElseThrow().getStatut());
            assertFalse(firstAccepted && secondAccepted, "a single-post offer cannot be over-allocated");

            Candidature firstAfter = candidatures.findById(first.getId()).orElseThrow();
            Candidature secondAfter = candidatures.findById(second.getId()).orElseThrow();
            Candidature winner = firstAccepted ? firstAfter : secondAfter;
            Candidature loser = firstAccepted ? secondAfter : firstAfter;
            assertTrue(winner.isPosteAttribue());
            assertEquals(StatutCandidature.RETENUE, winner.getStatut());
            assertFalse(loser.isPosteAttribue());
            assertEquals(StatutCandidature.RETENUE, loser.getStatut());
            assertEquals(firstHistoryBefore, historyCount(first.getId()));
            assertEquals(secondHistoryBefore, historyCount(second.getId()));
        } finally {
            start.countDown();
            executor.shutdownNow();
        }
    }

    private boolean attemptAcceptance(Authentication actor, UUID applicationId,
                                      CountDownLatch ready, CountDownLatch start) throws InterruptedException {
        ready.countDown();
        if (!start.await(5, TimeUnit.SECONDS)) {
            throw new IllegalStateException("concurrency test start barrier timed out");
        }
        try {
            acceptation.accepter(actor, applicationId);
            return true;
        } catch (IllegalArgumentException expectedForFullOffer) {
            return false;
        }
    }

    private Offre createPublishedOffer() {
        String marker = UUID.randomUUID().toString();
        Offre offer = tuteurOffres.creerOffre(actor("tuteur-alpha", "TUTEUR"),
                new OffreCommand("US07 concurrent " + marker, "Description " + marker,
                        "INFO", 12, "Rabat", 1));
        tuteurOffres.soumettreBrouillon(actor("tuteur-alpha", "TUTEUR"), offer.getId());
        responsableOffres.publier(actor("responsable-info", "RESPONSABLE"), offer.getId());
        return offres.findById(offer.getId()).orElseThrow();
    }

    private Candidature createRetained(User student, Offre offer) {
        Candidature application = depot.candidater(student.getId(), offer.getId(), "Lettre concurrente de test.");
        Authentication tutor = actor("tuteur-alpha", "TUTEUR");
        traitement.traiter(tutor, application.getId(), StatutCandidature.EN_ETUDE);
        traitement.traiter(tutor, application.getId(), StatutCandidature.RETENUE);
        return candidatures.findById(application.getId()).orElseThrow();
    }

    private User createStudent() {
        String login = "us07-concurrent-" + UUID.randomUUID();
        return utilisateurs.saveAndFlush(new User(login, "encoded-test-fixture", UserRole.ETUDIANT,
                filieres.findById("INFO").orElseThrow(), null));
    }

    private User student(String login) {
        return utilisateurs.findByLogin(login).orElseThrow();
    }

    private Authentication actor(String login, String role) {
        return UsernamePasswordAuthenticationToken.authenticated(login, "unused",
                List.of(new SimpleGrantedAuthority("ROLE_" + role)));
    }

    private long attributedCount(UUID offerId) {
        return jdbc.queryForObject("select count(*) from candidatures where offre_id = ? and poste_attribue = true",
                Long.class, offerId);
    }

    private long historyCount(UUID applicationId) {
        return jdbc.queryForObject("select count(*) from historique_statuts_candidature where candidature_id = ?",
                Long.class, applicationId);
    }
}
