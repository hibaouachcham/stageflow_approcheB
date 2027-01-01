package ma.stageflow.persistence;

import ma.stageflow.application.port.CandidatureTraitementRepository;
import ma.stageflow.domain.candidature.Candidature;
import ma.stageflow.domain.candidature.StatutCandidature;
import ma.stageflow.domain.user.User;
import ma.stageflow.domain.user.UserRole;
import ma.stageflow.persistence.repository.CandidatureRepository;
import ma.stageflow.persistence.repository.UserRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Transactional(readOnly = true)
public class CandidatureTraitementRepositoryAdapter implements CandidatureTraitementRepository {
    private final CandidatureRepository applications;
    private final UserRepository users;

    public CandidatureTraitementRepositoryAdapter(CandidatureRepository applications, UserRepository users) {
        this.applications = applications;
        this.users = users;
    }

    @Override
    public Optional<Candidature> findById(UUID candidatureId) {
        return applications.findDetailById(candidatureId);
    }

    @Override
    public Optional<User> findTutorByLogin(String login) {
        return users.findByLogin(login).filter(user -> user.getRole() == UserRole.TUTEUR);
    }

    @Override
    public List<Candidature> findByCompanyId(String companyId) {
        return applications.findByOffre_Entreprise_Identifiant(companyId);
    }

    @Override
    @Transactional
    public Candidature transitioner(UUID candidatureId, String actorLogin, StatutCandidature newStatus) {
        Candidature application = applications.findById(candidatureId)
                .orElseThrow(() -> new IllegalArgumentException("La candidature est introuvable."));
        User tutor = users.findByLogin(actorLogin).filter(user -> user.getRole() == UserRole.TUTEUR)
                .orElseThrow(() -> new IllegalArgumentException("Le tuteur est introuvable."));
        application.transitionner(tutor, Instant.now(), newStatus);
        return applications.save(application);
    }
}
