package ma.stageflow.web.controller;

import ma.stageflow.application.service.OffreConsultationService;
import ma.stageflow.application.service.CandidatureService;
import ma.stageflow.security.StageFlowPrincipal;
import ma.stageflow.web.form.CandidatureForm;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;

@Controller
@RequestMapping("/etudiant/offres")
public class OffreEtudiantController {
    private final OffreConsultationService offers;
    private final CandidatureService candidatures;

    public OffreEtudiantController(OffreConsultationService offers, CandidatureService candidatures) {
        this.offers = offers;
        this.candidatures = candidatures;
    }

    @GetMapping
    public String list(Authentication actor,
                       @RequestParam(name = "motCle", required = false) String keyword,
                       @RequestParam(name = "lieu", required = false) String location,
                       Model model) {
        model.addAttribute("offres", offers.listerOffres(actor, keyword, location));
        model.addAttribute("motCle", keyword);
        model.addAttribute("lieu", location);
        return "etudiant/offres";
    }

    @GetMapping("/{offreId}/candidater")
    public String applicationForm(@PathVariable UUID offreId, Model model) {
        model.addAttribute("offreId", offreId);
        model.addAttribute("form", new CandidatureForm());
        return "etudiant/candidature-formulaire";
    }

    @PostMapping("/{offreId}/candidater")
    public String apply(@PathVariable UUID offreId, @AuthenticationPrincipal StageFlowPrincipal principal,
                        @ModelAttribute("form") CandidatureForm form, Model model,
                        HttpServletResponse response, RedirectAttributes redirectAttributes) {
        try {
            candidatures.candidater(principal.getUserId(), offreId, form.getLettreMotivation());
            redirectAttributes.addFlashAttribute("message", "Votre candidature a été envoyée.");
            return "redirect:/etudiant/offres";
        } catch (IllegalArgumentException exception) {
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            model.addAttribute("offreId", offreId);
            model.addAttribute("erreur", exception.getMessage());
            return "etudiant/candidature-formulaire";
        }
    }
}
