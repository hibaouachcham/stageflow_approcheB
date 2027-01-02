package ma.stageflow.persistence;

import ma.stageflow.application.port.CandidatureAcceptationRepository;
import ma.stageflow.domain.candidature.Candidature;
import ma.stageflow.domain.candidature.StatutCandidature;
import ma.stageflow.domain.offer.Offre;
import ma.stageflow.domain.user.User;
import ma.stageflow.domain.user.UserRole;
import ma.stageflow.persistence.repository.CandidatureRepository;
import ma.stageflow.persistence.repository.OffreRepository;
import ma.stageflow.persistence.repository.UserRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Transactional(readOnly = true)
public class CandidatureAcceptationRepositoryAdapter implements CandidatureAcceptationRepository {
    private static final EnumSet<StatutCandidature> ACTIVE_STATUSES = EnumSet.of(
            StatutCandidature.SOUMISE, StatutCandidature.EN_ETUDE, StatutCandidature.RETENUE);

    private final UserRepository users;
    private final CandidatureRepository candidatures;
    private final OffreRepository offres;

    public CandidatureAcceptationRepositoryAdapter(UserRepository users,
            CandidatureRepository candidatures, OffreRepository offres) {
        this.users = users;
        this.candidatures = candidatures;
        this.offres = offres;
    }

    @Override
    public Optional<User> findStudentByLogin(String login) {
        return users.findByLogin(login).filter(user -> user.getRole() == UserRole.ETUDIANT);
    }

    @Override
    public Optional<User> findStudentByLoginForUpdate(String login) {
        return users.findByLoginForUpdate(login).filter(user -> user.getRole() == UserRole.ETUDIANT);
    }

    @Override
    public Optional<Candidature> findCandidatureByIdForUpdate(UUID candidatureId) {
        return candidatures.findByIdForUpdate(candidatureId);
    }

    @Override
    public Optional<Offre> findOffreByIdForUpdate(UUID offreId) {
        return offres.findByIdForUpdate(offreId);
    }

    @Override
    public List<Candidature> findByStudentId(UUID studentId) {
        return candidatures.findAllByEtudiant_Id(studentId);
    }

    @Override
    public List<Candidature> findActiveByStudentIdForUpdate(UUID studentId) {
        return candidatures.findActiveByStudentIdForUpdate(studentId, ACTIVE_STATUSES);
    }

    @Override
    public long countAttributedPostsByOffreId(UUID offreId) {
        return candidatures.countByOffre_IdAndPosteAttribueTrue(offreId);
    }

    @Override
    @Transactional
    public Candidature saveCandidature(Candidature candidature) {
        return candidatures.save(candidature);
    }

    @Override
    @Transactional
    public Offre saveOffre(Offre offre) {
        return offres.save(offre);
    }
}
