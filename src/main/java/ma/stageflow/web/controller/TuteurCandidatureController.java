package ma.stageflow.web.controller;

import ma.stageflow.application.service.CandidatureTraitementService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpServletResponse;

import java.util.Map;
import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/tuteur/candidatures")
public class TuteurCandidatureController {
    private static final String CANDIDATURE_INTROUVABLE_VIEW = "tuteur/candidature-introuvable";
    private static final Map<StatutCandidature, String> STATUS_LABELS = Map.of(
            StatutCandidature.SOUMISE, "Soumise",
            StatutCandidature.EN_ETUDE, "En étude",
            StatutCandidature.RETENUE, "Retenue",
            StatutCandidature.REFUSEE, "Refusée",
            StatutCandidature.RETIREE, "Retirée");

    private final CandidatureTraitementService applications;

    public TuteurCandidatureController(CandidatureTraitementService applications) {
        this.applications = applications;
    }

    @GetMapping
    public String lister(Authentication actor, Model model) {
        model.addAttribute("candidatures", applications.listerCandidatures(actor));
        model.addAttribute("libellesStatut", STATUS_LABELS);
        return "tuteur/candidatures";
    }

    @GetMapping("/{candidatureId}")
    public String consulter(@PathVariable UUID candidatureId, Authentication actor, Model model,
                            HttpServletResponse response) {
        try {
            addApplication(model, applications.consulterCandidature(actor, candidatureId));
            return "tuteur/candidature-detail";
        } catch (AccessDeniedException exception) {
            response.setStatus(HttpStatus.NOT_FOUND.value());
            return CANDIDATURE_INTROUVABLE_VIEW;
        }
    }

    @PostMapping("/{candidatureId}/traiter")
    public String traiter(@PathVariable UUID candidatureId, @RequestParam StatutCandidature statut,
                          Authentication actor, Model model, HttpServletResponse response,
                          RedirectAttributes redirectAttributes) {
        try {
            applications.traiter(actor, candidatureId, statut);
            redirectAttributes.addFlashAttribute("message", "Le statut de la candidature a été mis à jour.");
            return "redirect:/tuteur/candidatures";
        } catch (IllegalArgumentException exception) {
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            try {
                addApplication(model, applications.consulterCandidature(actor, candidatureId));
            } catch (AccessDeniedException | IllegalArgumentException ignored) {
                response.setStatus(HttpStatus.NOT_FOUND.value());
                return CANDIDATURE_INTROUVABLE_VIEW;
            }
            model.addAttribute("erreur", exception.getMessage());
            return "tuteur/candidature-detail";
        } catch (AccessDeniedException exception) {
            response.setStatus(HttpStatus.NOT_FOUND.value());
            return CANDIDATURE_INTROUVABLE_VIEW;
        }
    }

    private void addApplication(Model model, Candidature application) {
        model.addAttribute("candidature", application);
        model.addAttribute("statuts", allowedStatuses(application.getStatut()));
        model.addAttribute("libellesStatut", STATUS_LABELS);
    }

    private List<StatutCandidature> allowedStatuses(StatutCandidature current) {
        return switch (current) {
            case SOUMISE -> List.of(StatutCandidature.EN_ETUDE);
            case EN_ETUDE -> List.of(StatutCandidature.RETENUE, StatutCandidature.REFUSEE);
            case RETENUE, REFUSEE, RETIREE -> List.of();
        };
    }
}
