package ma.stageflow.application.port;

import ma.stageflow.domain.candidature.Candidature;
import ma.stageflow.domain.offer.Offre;
import ma.stageflow.domain.user.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CandidatureAcceptationRepository {
    Optional<User> findStudentByLogin(String login);

    Optional<User> findStudentByLoginForUpdate(String login);

    Optional<Candidature> findCandidatureByIdForUpdate(UUID candidatureId);

    Optional<Offre> findOffreByIdForUpdate(UUID offreId);

    List<Candidature> findByStudentId(UUID studentId);

    List<Candidature> findActiveByStudentIdForUpdate(UUID studentId);

    long countAttributedPostsByOffreId(UUID offreId);

    Candidature saveCandidature(Candidature candidature);

    Offre saveOffre(Offre offre);
}
