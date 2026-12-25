package ma.stageflow.web.controller;

import ma.stageflow.application.command.OffreCommand;
import ma.stageflow.application.error.TransitionOffreInterditeException;
import ma.stageflow.application.service.OffreService;
import ma.stageflow.domain.offer.Offre;
import ma.stageflow.web.form.OffreForm;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpServletResponse;

import java.util.UUID;

@Controller
public class OffreController {
    private static final String OFFERS_REDIRECT = "redirect:/offres";

    private final OffreService offers;

    public OffreController(OffreService offers) {
        this.offers = offers;
    }

    @GetMapping("/offres")
    public String list(Authentication actor, Model model) {
        model.addAttribute("offres", offers.listerOffres(actor));
        return "offres/liste";
    }

    @GetMapping("/offres/nouvelle")
    public String newOffer(Authentication actor, Model model) {
        return showForm(actor, new OffreForm(), null, model, null);
    }

    @PostMapping("/offres")
    public String create(Authentication actor, @ModelAttribute OffreForm form, Model model) {
        try {
            OffreCommand command = form.toCommand();
            offers.creerOffre(actor, command);
            return OFFERS_REDIRECT;
        } catch (IllegalArgumentException exception) {
            return showForm(actor, form, null, model, exception.getMessage());
        }
    }

    @GetMapping("/offres/{id}/modifier")
    public String edit(Authentication actor, @PathVariable UUID id, Model model) {
        Offre offer = offers.obtenirOffre(actor, id);
        return showForm(actor, toForm(offer), id, model, null);
    }

    @PostMapping("/offres/{id}/modifier")
    public String update(Authentication actor, @PathVariable UUID id,
                         @ModelAttribute OffreForm form, Model model, HttpServletResponse response) {
        try {
            offers.modifierBrouillon(actor, id, form.toCommand());
            return OFFERS_REDIRECT;
        } catch (IllegalArgumentException exception) {
            return showForm(actor, form, id, model, exception.getMessage());
        } catch (TransitionOffreInterditeException exception) {
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            return showForm(actor, toForm(offers.obtenirOffre(actor, id)), id, model, exception.getMessage());
        }
    }

    @PostMapping("/offres/{id}/soumettre")
    public String submit(Authentication actor, @PathVariable UUID id, Model model,
                         HttpServletResponse response, RedirectAttributes redirectAttributes) {
        try {
            offers.soumettreBrouillon(actor, id);
            redirectAttributes.addFlashAttribute("message", "L’offre a été soumise au responsable.");
            return OFFERS_REDIRECT;
        } catch (TransitionOffreInterditeException exception) {
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            return showForm(actor, toForm(offers.obtenirOffre(actor, id)), id, model, exception.getMessage());
        }
    }

    private String showForm(Authentication actor, OffreForm form, UUID id, Model model, String error) {
        model.addAttribute("form", form);
        model.addAttribute("offreId", id);
        model.addAttribute("filieres", offers.filieresCiblables(actor));
        model.addAttribute("erreur", error);
        model.addAttribute("edition", id != null);
        return "offres/formulaire";
    }

    private OffreForm toForm(Offre offer) {
        OffreForm form = new OffreForm();
        form.setTitre(offer.getTitre());
        form.setDescription(offer.getDescription());
        form.setFiliereCiblee(offer.getFiliereCiblee().getIdentifiant());
        form.setDureeSemaines(String.valueOf(offer.getDureeSemaines()));
        form.setLieu(offer.getLieu());
        form.setNombrePostes(String.valueOf(offer.getNombrePostes()));
        return form;
    }
}

@ControllerAdvice
class OffreAccessExceptionHandler {
    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String hideOutOfScopeOffer() {
        return "erreurs/introuvable";
    }
}
