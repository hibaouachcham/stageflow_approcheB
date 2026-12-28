package ma.stageflow.web.controller;

import jakarta.servlet.http.HttpServletResponse;
import ma.stageflow.application.error.TransitionOffreInterditeException;
import ma.stageflow.application.service.OffreExamenService;
import ma.stageflow.domain.offer.Offre;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;

@Controller
@RequestMapping("/responsable/offres")
public class ResponsableOffreController {
    private static final String LIST_VIEW = "responsable/offres";
    private static final String OFFERS_REDIRECT = "redirect:/responsable/offres";

    private final OffreExamenService offers;

    public ResponsableOffreController(OffreExamenService offers) {
        this.offers = offers;
    }

    @GetMapping
    public String list(Authentication actor, Model model) {
        return showList(actor, model, null);
    }

    @PostMapping("/{id}/publier")
    public String publish(Authentication actor, @PathVariable UUID id, Model model,
                          HttpServletResponse response, RedirectAttributes redirectAttributes) {
        try {
            offers.publier(actor, id);
            redirectAttributes.addFlashAttribute("message", "L’offre a été publiée.");
            return OFFERS_REDIRECT;
        } catch (TransitionOffreInterditeException exception) {
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            return showList(actor, model, exception.getMessage());
        }
    }

    @PostMapping("/{id}/refuser")
    public String refuse(Authentication actor, @PathVariable UUID id,
                         @RequestParam(name = "motifRefus", required = false) String motifRefus,
                         Model model, HttpServletResponse response, RedirectAttributes redirectAttributes) {
        try {
            offers.refuser(actor, id, motifRefus);
            redirectAttributes.addFlashAttribute("message", "L’offre a été renvoyée au tuteur.");
            return OFFERS_REDIRECT;
        } catch (IllegalArgumentException exception) {
            return showList(actor, model, exception.getMessage());
        } catch (TransitionOffreInterditeException exception) {
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            return showList(actor, model, exception.getMessage());
        }
    }

    private String showList(Authentication actor, Model model, String error) {
        model.addAttribute("offres", offers.listerOffresSoumises(actor));
        model.addAttribute("erreur", error);
        return LIST_VIEW;
    }
}
