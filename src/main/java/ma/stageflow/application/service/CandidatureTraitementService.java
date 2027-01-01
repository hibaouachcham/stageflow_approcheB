package ma.stageflow.application.service;

import ma.stageflow.application.port.CandidatureTraitementRepository;
import ma.stageflow.domain.candidature.Candidature;
import ma.stageflow.domain.candidature.StatutCandidature;
import ma.stageflow.domain.user.User;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class CandidatureTraitementService {
    private final CandidatureTraitementRepository applications;
    private final AccessScopeService accessScope;

    public CandidatureTraitementService(CandidatureTraitementRepository applications,
                                        AccessScopeService accessScope) {
        this.applications = applications;
        this.accessScope = accessScope;
    }

    public List<Candidature> listerCandidatures(Authentication actor) {
        User tutor = requireTutor(actor);
        if (tutor.getEntreprise() == null) {
            throw denied();
        }
        return applications.findByCompanyId(tutor.getEntreprise().getIdentifiant());
    }

    public Candidature consulterCandidature(Authentication actor, UUID candidatureId) {
        if (candidatureId == null) {
            throw denied();
        }
        accessScope.requireTutorApplication(actor, candidatureId.toString());
        return applications.findById(candidatureId)
                .orElseThrow(() -> new IllegalArgumentException("La candidature est introuvable."));
    }

    @Transactional
    public Candidature traiter(Authentication actor, UUID candidatureId, StatutCandidature newStatus) {
        if (candidatureId == null || newStatus == null) {
            throw new IllegalArgumentException("Transition de candidature interdite.");
        }
        accessScope.requireTutorApplication(actor, candidatureId.toString());
        Candidature application = applications.findById(candidatureId)
                .orElseThrow(() -> new IllegalArgumentException("La candidature est introuvable."));
        if (!Candidature.transitionAutorisee(application.getStatut(), newStatus)) {
            throw new IllegalArgumentException("Transition de candidature interdite.");
        }
        return applications.transitioner(candidatureId, actor.getName(), newStatus);
    }

    private User requireTutor(Authentication actor) {
        if (actor == null || !actor.isAuthenticated() || actor.getName() == null) {
            throw denied();
        }
        User tutor = applications.findTutorByLogin(actor.getName()).orElseThrow(this::denied);
        if (tutor.getEntreprise() == null) {
            throw denied();
        }
        return tutor;
    }

    private AccessDeniedException denied() {
        return new AccessDeniedException("Accès refusé.");
    }
}
