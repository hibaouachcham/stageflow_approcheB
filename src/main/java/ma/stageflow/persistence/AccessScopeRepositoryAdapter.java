package ma.stageflow.persistence;

import ma.stageflow.application.port.AccessScopeRepository;
import ma.stageflow.domain.candidature.Candidature;
import ma.stageflow.domain.offer.Offre;
import ma.stageflow.domain.user.User;
import ma.stageflow.domain.user.UserRole;
import ma.stageflow.persistence.repository.CandidatureRepository;
import ma.stageflow.persistence.repository.OffreRepository;
import ma.stageflow.persistence.repository.UserRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Repository
@Transactional(readOnly = true)
public class AccessScopeRepositoryAdapter implements AccessScopeRepository {
    private final UserRepository users;
    private final OffreRepository offers;
    private final CandidatureRepository applications;

    public AccessScopeRepositoryAdapter(UserRepository users, OffreRepository offers,
                                        CandidatureRepository applications) {
        this.users = users;
        this.offers = offers;
        this.applications = applications;
    }

    @Override
    public boolean isApplicationOwnedByStudent(String applicationId, String login) {
        User actor = findUser(login, UserRole.ETUDIANT);
        Candidature application = findApplication(applicationId);
        return actor != null && application != null
                && application.getEtudiant().getId().equals(actor.getId());
    }

    @Override
    public boolean isOfferOwnedByTutorCompany(String offerId, String login) {
        User actor = findUser(login, UserRole.TUTEUR);
        Offre offer = findOffer(offerId);
        return actor != null && actor.getEntreprise() != null && offer != null
                && offer.getEntreprise().getIdentifiant().equals(actor.getEntreprise().getIdentifiant());
    }

    @Override
    public boolean isApplicationForTutorCompany(String applicationId, String login) {
        User actor = findUser(login, UserRole.TUTEUR);
        Candidature application = findApplication(applicationId);
        return actor != null && actor.getEntreprise() != null && application != null
                && application.getOffre().getEntreprise().getIdentifiant()
                .equals(actor.getEntreprise().getIdentifiant());
    }

    @Override
    public boolean isOfferTargetedToManagerProgram(String offerId, String login) {
        User actor = findUser(login, UserRole.RESPONSABLE);
        Offre offer = findOffer(offerId);
        return actor != null && actor.getFiliere() != null && offer != null
                && offer.getFiliereCiblee().getIdentifiant().equals(actor.getFiliere().getIdentifiant());
    }

    private User findUser(String login, UserRole requiredRole) {
        return users.findByLogin(login).filter(user -> user.getRole() == requiredRole).orElse(null);
    }

    private Offre findOffer(String offerId) {
        return parseId(offerId).flatMap(offers::findById).orElse(null);
    }

    private Candidature findApplication(String applicationId) {
        return parseId(applicationId).flatMap(applications::findById).orElse(null);
    }

    private java.util.Optional<UUID> parseId(String id) {
        try {
            return java.util.Optional.of(UUID.fromString(id));
        } catch (IllegalArgumentException exception) {
            return java.util.Optional.empty();
        }
    }
}
