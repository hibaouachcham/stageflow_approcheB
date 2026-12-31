package ma.stageflow.testing;

import ma.stageflow.application.command.OffreCommand;
import ma.stageflow.application.service.CandidatureService;
import ma.stageflow.application.service.OffreExamenService;
import ma.stageflow.application.service.OffreService;
import ma.stageflow.domain.candidature.Candidature;
import ma.stageflow.domain.candidature.StatutCandidature;
import ma.stageflow.domain.offer.Offre;
import ma.stageflow.domain.user.User;
import ma.stageflow.persistence.repository.CandidatureRepository;
import ma.stageflow.persistence.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** H2 integration coverage for US-05 CA01 to CA04. */
@SpringBootTest(properties =
        "spring.datasource.url=jdbc:h2:mem:stageflow_candidature_integration;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE")
@ActiveProfiles("test")
@Transactional
class CandidatureWorkflowIntegrationTest {
    private final CandidatureService applications;
    private final OffreService tutorOffers;
    private final OffreExamenService managerOffers;
    private final CandidatureRepository candidatureRepository;
    private final UserRepository users;
    private final JdbcTemplate jdbc;

    @Autowired
    CandidatureWorkflowIntegrationTest(CandidatureService applications, OffreService tutorOffers,
                                       OffreExamenService managerOffers,
                                       CandidatureRepository candidatureRepository,
                                       UserRepository users, JdbcTemplate jdbc) {
        this.applications = applications;
        this.tutorOffers = tutorOffers;
        this.managerOffers = managerOffers;
        this.candidatureRepository = candidatureRepository;
        this.users = users;
        this.jdbc = jdbc;
    }

    @Test
    void ca01PersistsLetterAndSubmittedStatus() {
        Offre offer = createAndPublish("INFO");
        String letter = "Je souhaite effectuer ce stage.";

        Candidature created = applications.candidater(studentId("etudiant-info"), offer.getId(), letter);

        Candidature persisted = candidatureRepository.findById(created.getId()).orElseThrow();
        assertEquals(letter, persisted.getLettreMotivation());
        assertEquals(StatutCandidature.SOUMISE, persisted.getStatut());
    }

    @Test
    void ca01DoesNotPersistMissingOrBlankMotivationLetter() {
        Offre offer = createAndPublish("INFO");
        long before = candidatureRepository.count();

        assertThrows(IllegalArgumentException.class,
                () -> applications.candidater(studentId("etudiant-info"), offer.getId(), null));
        assertThrows(IllegalArgumentException.class,
                () -> applications.candidater(studentId("etudiant-info"), offer.getId(), "  \t"));

        assertEquals(before, candidatureRepository.count());
    }

    @Test
    void ca02RejectsUnpublishedAndForeignProgramOffersWithoutPersistence() {
        Offre draft = tutorOffers.creerOffre(actor("tuteur-alpha"),
                new OffreCommand("Brouillon US05 " + UUID.randomUUID(), "Description", "INFO", 12, "Rabat", 1));
        Offre otherProgram = createAndPublish("RESEAUX");
        long before = candidatureRepository.count();

        assertThrows(IllegalArgumentException.class,
                () -> applications.candidater(studentId("etudiant-info"), draft.getId(), "Motivation"));
        assertThrows(IllegalArgumentException.class,
                () -> applications.candidater(studentId("etudiant-info"), otherProgram.getId(), "Motivation"));

        assertEquals(before, candidatureRepository.count());
    }

    @Test
    void ca03RejectsServiceDuplicateAndDatabaseUniqueStudentOfferPair() {
        Offre offer = createAndPublish("INFO");
        User student = users.findByLogin("etudiant-info").orElseThrow();
        Candidature first = applications.candidater(studentId("etudiant-info"), offer.getId(), "Première lettre");

        assertThrows(IllegalArgumentException.class,
                () -> applications.candidater(studentId("etudiant-info"), offer.getId(), "Seconde lettre"));
        assertEquals(1, candidatureRepository.findAll().stream()
                .filter(candidate -> candidate.getEtudiant().getLogin().equals("etudiant-info")
                        && candidate.getOffre().getId().equals(offer.getId())).count());
        assertTrue(candidatureRepository.existsById(first.getId()));
        assertThrows(DataIntegrityViolationException.class, () ->
                candidatureRepository.saveAndFlush(new Candidature(student, offer, "Doublon direct")));
    }

    @Test
    void ca04AllowsFifthActiveAndIgnoresRefusedAndWithdrawnApplications() {
        Offre target = createAndPublish("INFO");
        User student = users.findByLogin("etudiant-info").orElseThrow();
        for (int index = 0; index < 4; index++) {
            Offre existing = createAndPublish("INFO");
            Candidature active = candidatureRepository.saveAndFlush(
                    new Candidature(student, existing, "Lettre " + index));
            String status = switch (index) {
                case 0 -> "SOUMISE";
                case 1 -> "EN_ETUDE";
                case 2 -> "RETENUE";
                default -> "SOUMISE";
            };
            jdbc.update("update candidatures set statut = ? where id = ?", status, active.getId());
        }
        Candidature refused = candidatureRepository.saveAndFlush(
                new Candidature(student, createAndPublish("INFO"), "Lettre refusée"));
        Candidature withdrawn = candidatureRepository.saveAndFlush(
                new Candidature(student, createAndPublish("INFO"), "Lettre retirée"));
        jdbc.update("update candidatures set statut = ? where id = ?", "REFUSEE", refused.getId());
        jdbc.update("update candidatures set statut = ? where id = ?", "RETIREE", withdrawn.getId());

        Candidature fifth = applications.candidater(studentId("etudiant-info"), target.getId(), "Cinquième active");
        Offre sixthTarget = createAndPublish("INFO");

        assertEquals(StatutCandidature.SOUMISE, fifth.getStatut());
        assertThrows(IllegalArgumentException.class,
                () -> applications.candidater(studentId("etudiant-info"), sixthTarget.getId(), "Sixième active"));
    }

    private Offre createAndPublish(String programId) {
        String marker = UUID.randomUUID().toString();
        Offre offer = tutorOffers.creerOffre(actor("tuteur-alpha"),
                new OffreCommand("US05 " + marker, "Description " + marker, programId, 12, "Rabat", 1));
        tutorOffers.soumettreBrouillon(actor("tuteur-alpha"), offer.getId());
        managerOffers.publier(actor("RESEAUX".equals(programId)
                ? "responsable-reseaux" : "responsable-info"), offer.getId());
        return offer;
    }

    private Authentication actor(String login) {
        return UsernamePasswordAuthenticationToken.authenticated(login, "unused",
                List.of(() -> "ROLE_" + (login.startsWith("etudiant") ? "ETUDIANT"
                        : login.startsWith("responsable") ? "RESPONSABLE" : "TUTEUR")));
    }

    private UUID studentId(String login) {
        return users.findByLogin(login).orElseThrow().getId();
    }
}
