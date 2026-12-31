package ma.stageflow.persistence;

import ma.stageflow.application.port.CandidatureWorkflowRepository;
import ma.stageflow.domain.candidature.Candidature;
import ma.stageflow.domain.candidature.StatutCandidature;
import ma.stageflow.domain.offer.Offre;
import ma.stageflow.domain.user.User;
import ma.stageflow.persistence.repository.CandidatureRepository;
import ma.stageflow.persistence.repository.OffreRepository;
import ma.stageflow.persistence.repository.UserRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.Optional;
import java.util.UUID;

@Repository
@Transactional(readOnly = true)
public class CandidatureWorkflowRepositoryAdapter implements CandidatureWorkflowRepository {
    private static final EnumSet<StatutCandidature> ACTIVE_STATUSES = EnumSet.of(
            StatutCandidature.SOUMISE, StatutCandidature.EN_ETUDE, StatutCandidature.RETENUE);

    private final UserRepository users;
    private final OffreRepository offers;
    private final CandidatureRepository applications;

    public CandidatureWorkflowRepositoryAdapter(UserRepository users, OffreRepository offers,
                                                CandidatureRepository applications) {
        this.users = users;
        this.offers = offers;
        this.applications = applications;
    }

    @Override
    public Optional<User> findStudentById(UUID studentId) {
        return users.findById(studentId);
    }

    @Override
    public Optional<Offre> findOfferById(UUID offerId) {
        return offers.findById(offerId);
    }

    @Override
    public boolean existsByStudentAndOffer(UUID studentId, UUID offerId) {
        return applications.existsByEtudiant_IdAndOffre_Id(studentId, offerId);
    }

    @Override
    public long countActiveByStudent(UUID studentId) {
        return applications.countByEtudiant_IdAndStatutIn(studentId, ACTIVE_STATUSES);
    }

    @Override
    @Transactional
    public Candidature save(Candidature candidature) {
        return applications.save(candidature);
    }
}
