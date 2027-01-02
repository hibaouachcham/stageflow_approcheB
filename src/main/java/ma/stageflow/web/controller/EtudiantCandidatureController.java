package ma.stageflow.web.controller;

import jakarta.servlet.http.HttpServletResponse;
import ma.stageflow.application.service.CandidatureAcceptationService;
import ma.stageflow.domain.candidature.Candidature;
import ma.stageflow.domain.candidature.StatutCandidature;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Controller
@RequestMapping("/etudiant/candidatures")
public class EtudiantCandidatureController {
    private static final String VIEW = "etudiant/candidatures";
    private static final Map<StatutCandidature, String> STATUS_LABELS = Map.of(
            StatutCandidature.SOUMISE, "Soumise",
            StatutCandidature.EN_ETUDE, "En étude",
            StatutCandidature.RETENUE, "Retenue",
            StatutCandidature.REFUSEE, "Refusée",
            StatutCandidature.RETIREE, "Retirée");

    private final CandidatureAcceptationService acceptations;

    public EtudiantCandidatureController(CandidatureAcceptationService acceptations) {
        this.acceptations = acceptations;
    }

    @GetMapping
    public String lister(Authentication actor, Model model) {
        addCandidatures(model, acceptations.listerCandidatures(actor));
        return VIEW;
    }

    @PostMapping("/{candidatureId}/accepter")
    public String accepter(@PathVariable UUID candidatureId, Authentication actor, Model model,
                           HttpServletResponse response, RedirectAttributes redirectAttributes) {
        try {
            acceptations.accepter(actor, candidatureId);
            redirectAttributes.addFlashAttribute("message", "Le poste vous a été attribué.");
            return "redirect:/etudiant/candidatures";
        } catch (AccessDeniedException exception) {
            response.setStatus(HttpStatus.NOT_FOUND.value());
            model.addAttribute("erreur", "La candidature est introuvable.");
            addCandidatures(model, List.of());
            return VIEW;
        } catch (IllegalArgumentException exception) {
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            model.addAttribute("erreur", exception.getMessage());
            addCandidatures(model, acceptations.listerCandidatures(actor));
            return VIEW;
        }
    }

    private void addCandidatures(Model model, List<Candidature> candidatures) {
        model.addAttribute("candidatures", candidatures);
        model.addAttribute("libellesStatut", STATUS_LABELS);
    }
}
