package ma.stageflow.application.port;

import ma.stageflow.domain.candidature.Candidature;
import ma.stageflow.domain.offer.Offre;
import ma.stageflow.domain.user.User;

import java.util.Optional;
import java.util.UUID;

public interface CandidatureWorkflowRepository {
    Optional<User> findStudentById(UUID studentId);

    Optional<Offre> findOfferById(UUID offerId);

    boolean existsByStudentAndOffer(UUID studentId, UUID offerId);

    long countActiveByStudent(UUID studentId);

    Candidature save(Candidature candidature);
}
