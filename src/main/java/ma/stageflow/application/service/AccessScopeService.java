package ma.stageflow.application.service;

import ma.stageflow.application.port.AccessScopeRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class AccessScopeService {
    private final AccessScopeRepository scopes;

    public AccessScopeService(AccessScopeRepository scopes) {
        this.scopes = scopes;
    }

    public void requireStudentApplication(Authentication actor, String applicationId) {
        String login = requireRole(actor, "ROLE_ETUDIANT");
        if (!scopes.isApplicationOwnedByStudent(applicationId, login)) {
            throw denied();
        }
    }

    public void requireTutorOffer(Authentication actor, String offerId) {
        String login = requireRole(actor, "ROLE_TUTEUR");
        if (!scopes.isOfferOwnedByTutorCompany(offerId, login)) {
            throw denied();
        }
    }

    public void requireTutorApplication(Authentication actor, String applicationId) {
        String login = requireRole(actor, "ROLE_TUTEUR");
        if (!scopes.isApplicationForTutorCompany(applicationId, login)) {
            throw denied();
        }
    }

    public void requireManagerOffer(Authentication actor, String offerId) {
        String login = requireRole(actor, "ROLE_RESPONSABLE");
        if (!scopes.isOfferTargetedToManagerProgram(offerId, login)) {
            throw denied();
        }
    }

    private String requireRole(Authentication actor, String role) {
        if (actor == null || !actor.isAuthenticated()
                || actor.getAuthorities().stream().noneMatch(authority -> role.equals(authority.getAuthority()))) {
            throw denied();
        }
        return actor.getName();
    }

    private AccessDeniedException denied() {
        return new AccessDeniedException("Accès refusé.");
    }
}
