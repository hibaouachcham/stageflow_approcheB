package ma.stageflow.persistence;

import ma.stageflow.domain.candidature.Candidature;
import ma.stageflow.domain.entreprise.Entreprise;
import ma.stageflow.domain.filiere.Filiere;
import ma.stageflow.domain.offer.Offre;
import ma.stageflow.domain.user.User;
import ma.stageflow.domain.user.UserRole;
import ma.stageflow.persistence.repository.CandidatureRepository;
import ma.stageflow.persistence.repository.EntrepriseRepository;
import ma.stageflow.persistence.repository.FiliereRepository;
import ma.stageflow.persistence.repository.OffreRepository;
import ma.stageflow.persistence.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Integration tests for access scopes resolved from persisted JPA associations. */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AccessScopeRepositoryAdapterIntegrationTest {
    @Autowired
    private AccessScopeRepositoryAdapter adapter;

    @Autowired
    private UserRepository users;

    @Autowired
    private FiliereRepository filieres;

    @Autowired
    private EntrepriseRepository entreprises;

    @Autowired
    private OffreRepository offers;

    @Autowired
    private CandidatureRepository applications;

    private String suffix;
    private User student;
    private User otherStudent;
    private User tutor;
    private User otherTutor;
    private User tutorWithoutCompany;
    private User manager;
    private User otherManager;
    private User managerWithoutProgram;
    private User wrongRole;
    private Offre offer;
    private Offre otherOffer;
    private Candidature application;
    private Candidature otherApplication;

    @BeforeEach
    void setUp() {
        suffix = UUID.randomUUID().toString().substring(0, 8);
        Filiere info = filieres.saveAndFlush(new Filiere("INFO-" + suffix, "Informatique"));
        Filiere networks = filieres.saveAndFlush(new Filiere("NET-" + suffix, "Réseaux"));
        Entreprise alpha = entreprises.saveAndFlush(new Entreprise("ALPHA-" + suffix, "Alpha"));
        Entreprise beta = entreprises.saveAndFlush(new Entreprise("BETA-" + suffix, "Beta"));

        student = saveUser("student", UserRole.ETUDIANT, info, null);
        otherStudent = saveUser("other-student", UserRole.ETUDIANT, networks, null);
        tutor = saveUser("tutor", UserRole.TUTEUR, null, alpha);
        otherTutor = saveUser("other-tutor", UserRole.TUTEUR, null, beta);
        tutorWithoutCompany = saveUser("tutor-no-company", UserRole.TUTEUR, null, null);
        manager = saveUser("manager", UserRole.RESPONSABLE, info, null);
        otherManager = saveUser("other-manager", UserRole.RESPONSABLE, networks, null);
        managerWithoutProgram = saveUser("manager-no-program", UserRole.RESPONSABLE, null, null);
        wrongRole = saveUser("wrong-role", UserRole.ETUDIANT, null, alpha);

        offer = offers.saveAndFlush(new Offre(tutor, alpha, info));
        otherOffer = offers.saveAndFlush(new Offre(otherTutor, beta, networks));
        application = applications.saveAndFlush(new Candidature(student, offer));
        otherApplication = applications.saveAndFlush(new Candidature(otherStudent, otherOffer));
    }

    @Test
    void studentScopeUsesPersistedApplicationOwnerAndRejectsAbsentAssociations() {
        assertTrue(adapter.isApplicationOwnedByStudent(applicationId(application), student.getLogin()));
        assertFalse(adapter.isApplicationOwnedByStudent(applicationId(application), otherStudent.getLogin()));
        assertFalse(adapter.isApplicationOwnedByStudent(applicationId(application), "missing-user-" + suffix));
        assertFalse(adapter.isApplicationOwnedByStudent(applicationId(application), wrongRole.getLogin()));
        assertFalse(adapter.isApplicationOwnedByStudent(UUID.randomUUID().toString(), student.getLogin()));
        assertFalse(adapter.isApplicationOwnedByStudent("not-a-uuid", student.getLogin()));
    }

    @Test
    void tutorOfferScopeUsesPersistedCompanyAndRejectsAbsentAssociations() {
        assertTrue(adapter.isOfferOwnedByTutorCompany(offerId(offer), tutor.getLogin()));
        assertFalse(adapter.isOfferOwnedByTutorCompany(offerId(offer), otherTutor.getLogin()));
        assertFalse(adapter.isOfferOwnedByTutorCompany(offerId(offer), "missing-user-" + suffix));
        assertFalse(adapter.isOfferOwnedByTutorCompany(offerId(offer), wrongRole.getLogin()));
        assertFalse(adapter.isOfferOwnedByTutorCompany(offerId(offer), tutorWithoutCompany.getLogin()));
        assertFalse(adapter.isOfferOwnedByTutorCompany(UUID.randomUUID().toString(), tutor.getLogin()));
        assertFalse(adapter.isOfferOwnedByTutorCompany("not-a-uuid", tutor.getLogin()));
    }

    @Test
    void tutorApplicationScopeUsesPersistedOfferCompanyAndRejectsAbsentAssociations() {
        assertTrue(adapter.isApplicationForTutorCompany(applicationId(application), tutor.getLogin()));
        assertFalse(adapter.isApplicationForTutorCompany(applicationId(application), otherTutor.getLogin()));
        assertFalse(adapter.isApplicationForTutorCompany(applicationId(application), "missing-user-" + suffix));
        assertFalse(adapter.isApplicationForTutorCompany(applicationId(application), wrongRole.getLogin()));
        assertFalse(adapter.isApplicationForTutorCompany(
                applicationId(application), tutorWithoutCompany.getLogin()));
        assertFalse(adapter.isApplicationForTutorCompany(
                applicationId(otherApplication), tutor.getLogin()));
        assertFalse(adapter.isApplicationForTutorCompany(UUID.randomUUID().toString(), tutor.getLogin()));
        assertFalse(adapter.isApplicationForTutorCompany("not-a-uuid", tutor.getLogin()));
    }

    @Test
    void managerOfferScopeUsesPersistedProgramAndRejectsAbsentAssociations() {
        assertTrue(adapter.isOfferTargetedToManagerProgram(offerId(offer), manager.getLogin()));
        assertFalse(adapter.isOfferTargetedToManagerProgram(offerId(offer), otherManager.getLogin()));
        assertFalse(adapter.isOfferTargetedToManagerProgram(offerId(offer), "missing-user-" + suffix));
        assertFalse(adapter.isOfferTargetedToManagerProgram(offerId(offer), wrongRole.getLogin()));
        assertFalse(adapter.isOfferTargetedToManagerProgram(
                offerId(offer), managerWithoutProgram.getLogin()));
        assertFalse(adapter.isOfferTargetedToManagerProgram(UUID.randomUUID().toString(), manager.getLogin()));
        assertFalse(adapter.isOfferTargetedToManagerProgram("not-a-uuid", manager.getLogin()));
    }

    private User saveUser(String label, UserRole role, Filiere filiere, Entreprise entreprise) {
        return users.saveAndFlush(new User(label + "-" + suffix, "test-hash", role, filiere, entreprise));
    }

    private String offerId(Offre persistedOffer) {
        return persistedOffer.getId().toString();
    }

    private String applicationId(Candidature persistedApplication) {
        return persistedApplication.getId().toString();
    }
}
