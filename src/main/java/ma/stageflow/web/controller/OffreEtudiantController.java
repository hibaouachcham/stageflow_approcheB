package ma.stageflow.web.controller;

import ma.stageflow.application.service.OffreConsultationService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/etudiant/offres")
public class OffreEtudiantController {
    private final OffreConsultationService offers;

    public OffreEtudiantController(OffreConsultationService offers) {
        this.offers = offers;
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
}
