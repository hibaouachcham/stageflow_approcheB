package ma.stageflow.application.service;

import ma.stageflow.application.port.CandidatureAcceptationRepository;
import ma.stageflow.domain.candidature.Candidature;
import ma.stageflow.domain.candidature.StatutCandidature;
import ma.stageflow.domain.offer.Offre;
import ma.stageflow.domain.offer.StatutOffre;
import ma.stageflow.domain.user.User;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class CandidatureAcceptationService {
    private final CandidatureAcceptationRepository acceptations;
    private final AccessScopeService accessScope;

    public CandidatureAcceptationService(CandidatureAcceptationRepository acceptations,
                                         AccessScopeService accessScope) {
        this.acceptations = acceptations;
        this.accessScope = accessScope;
    }

    public List<Candidature> listerCandidatures(Authentication actor) {
        String login = requireStudentLogin(actor);
        User student = acceptations.findStudentByLogin(login).orElseThrow(this::denied);
        return acceptations.findByStudentId(student.getId());
    }

    @Transactional
    public void accepter(Authentication actor, UUID candidatureId) {
        if (candidatureId == null) {
            throw new IllegalArgumentException("La candidature est introuvable.");
        }
        accessScope.requireStudentApplication(actor, candidatureId.toString());

        String login = actor.getName();
        User student = acceptations.findStudentByLoginForUpdate(login).orElseThrow(this::denied);
        Candidature selected = acceptations.findCandidatureByIdForUpdate(candidatureId)
                .orElseThrow(() -> new IllegalArgumentException("La candidature est introuvable."));
        if (!selected.getEtudiant().getId().equals(student.getId())) {
            throw denied();
        }
        if (selected.getStatut() != StatutCandidature.RETENUE || selected.isPosteAttribue()) {
            throw new IllegalArgumentException("Seule une candidature retenue non attribuée peut être acceptée.");
        }

        Offre offer = acceptations.findOffreByIdForUpdate(selected.getOffre().getId())
                .orElseThrow(() -> new IllegalArgumentException("L’offre est introuvable."));
        if (offer.getStatut() != StatutOffre.PUBLIEE) {
            throw new IllegalArgumentException("Cette offre n’est plus disponible.");
        }

        long attributedPosts = acceptations.countAttributedPostsByOffreId(offer.getId());
        if (attributedPosts >= offer.getNombrePostes()) {
            throw new IllegalArgumentException("Aucun poste n’est disponible pour cette offre.");
        }

        Instant now = Instant.now();
        selected.attribuerPoste();
        for (Candidature other : acceptations.findActiveByStudentIdForUpdate(student.getId())) {
            boolean isSelected = other == selected
                    || (other.getId() != null && other.getId().equals(selected.getId()));
            if (!isSelected) {
                other.retirerAutomatiquement(student, now);
                acceptations.saveCandidature(other);
            }
        }
        acceptations.saveCandidature(selected);

        if (attributedPosts + 1 == offer.getNombrePostes()) {
            offer.pourvoir(student, now);
            acceptations.saveOffre(offer);
        }
    }

    private String requireStudentLogin(Authentication actor) {
        if (actor == null || !actor.isAuthenticated() || actor.getName() == null
                || actor.getAuthorities().stream()
                .noneMatch(authority -> "ROLE_ETUDIANT".equals(authority.getAuthority()))) {
            throw denied();
        }
        return actor.getName();
    }

    private AccessDeniedException denied() {
        return new AccessDeniedException("Accès refusé.");
    }
}
