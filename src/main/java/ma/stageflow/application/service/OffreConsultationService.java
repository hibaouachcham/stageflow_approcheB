package ma.stageflow.application.service;

import ma.stageflow.application.port.OffreWorkflowRepository;
import ma.stageflow.domain.offer.Offre;
import ma.stageflow.domain.user.User;
import ma.stageflow.domain.user.UserRole;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class OffreConsultationService {
    private final OffreWorkflowRepository offers;

    public OffreConsultationService(OffreWorkflowRepository offers) {
        this.offers = offers;
    }

    public List<Offre> listerOffres(Authentication actor, String keyword, String location) {
        User student = requireStudent(actor);
        if (student.getFiliere() == null) {
            throw denied();
        }
        return offers.findPublishedOffersByProgramIdAndFilters(
                student.getFiliere().getIdentifiant(), normalize(keyword), normalize(location));
    }

    private User requireStudent(Authentication actor) {
        if (actor == null || !actor.isAuthenticated() || actor.getName() == null) {
            throw denied();
        }
        User user = offers.findUserByLogin(actor.getName()).orElseThrow(this::denied);
        if (user.getRole() != UserRole.ETUDIANT) {
            throw denied();
        }
        return user;
    }

    private String normalize(String filter) {
        if (filter == null) {
            return null;
        }
        String normalized = filter.trim();
        return normalized.isEmpty() ? null : normalized;
    }

    private AccessDeniedException denied() {
        return new AccessDeniedException("Accès refusé.");
    }
}
