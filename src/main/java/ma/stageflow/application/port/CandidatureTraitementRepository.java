package ma.stageflow.application.port;

import ma.stageflow.domain.candidature.Candidature;
import ma.stageflow.domain.candidature.StatutCandidature;
import ma.stageflow.domain.user.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CandidatureTraitementRepository {
    Optional<Candidature> findById(UUID candidatureId);

    Optional<User> findTutorByLogin(String login);

    List<Candidature> findByCompanyId(String companyId);

    Candidature transitioner(UUID candidatureId, String actorLogin, StatutCandidature newStatus);
}
