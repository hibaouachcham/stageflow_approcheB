package ma.stageflow.application.service;

import ma.stageflow.application.port.CandidatureWorkflowRepository;
import ma.stageflow.domain.candidature.Candidature;
import ma.stageflow.domain.offer.Offre;
import ma.stageflow.domain.offer.StatutOffre;
import ma.stageflow.domain.user.User;
import ma.stageflow.domain.user.UserRole;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class CandidatureService {
    private static final long MAX_ACTIVE_APPLICATIONS = 5;

    private final CandidatureWorkflowRepository applications;

    public CandidatureService(CandidatureWorkflowRepository applications) {
        this.applications = applications;
    }

    @Transactional
    public Candidature candidater(UUID etudiantId, UUID offreId, String lettreMotivation) {
        if (etudiantId == null) {
            throw new IllegalArgumentException("L’étudiant est introuvable.");
        }
        if (lettreMotivation == null || lettreMotivation.isBlank()) {
            throw new IllegalArgumentException("La lettre de motivation est obligatoire.");
        }

        User student = applications.findStudentById(etudiantId)
                .filter(user -> user.getRole() == UserRole.ETUDIANT)
                .orElseThrow(() -> new IllegalArgumentException("L’étudiant est introuvable."));
        Offre offer = applications.findOfferById(offreId)
                .orElseThrow(() -> new IllegalArgumentException("L’offre est introuvable."));

        if (offer.getStatut() != StatutOffre.PUBLIEE
                || student.getFiliere() == null
                || offer.getFiliereCiblee() == null
                || !student.getFiliere().getIdentifiant().equals(offer.getFiliereCiblee().getIdentifiant())) {
            throw new IllegalArgumentException("Cette offre n’est pas accessible pour votre filière.");
        }
        if (applications.existsByStudentAndOffer(etudiantId, offreId)) {
            throw new IllegalArgumentException("Vous avez déjà candidaté à cette offre.");
        }
        if (applications.countActiveByStudent(etudiantId) >= MAX_ACTIVE_APPLICATIONS) {
            throw new IllegalArgumentException("Vous avez atteint la limite de cinq candidatures actives.");
        }

        return applications.save(new Candidature(student, offer, lettreMotivation));
    }
}
