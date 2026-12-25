package ma.stageflow.application.service;

import ma.stageflow.application.command.OffreCommand;
import ma.stageflow.application.error.TransitionOffreInterditeException;
import ma.stageflow.application.port.OffreWorkflowRepository;
import ma.stageflow.domain.filiere.Filiere;
import ma.stageflow.domain.offer.Offre;
import ma.stageflow.domain.offer.OffreDetails;
import ma.stageflow.domain.user.User;
import ma.stageflow.domain.user.UserRole;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class OffreService {
    private final OffreWorkflowRepository offers;

    public OffreService(OffreWorkflowRepository offers) {
        this.offers = offers;
    }

    public Offre creerOffre(Authentication actor, OffreCommand command) {
        User tutor = requireTutor(actor);
        ValidatedOffer validated = validate(command);
        if (tutor.getEntreprise() == null) {
            throw denied();
        }
        OffreDetails details = new OffreDetails(validated.title(), validated.description(),
                validated.duration(), validated.location(), validated.positions());
        Offre offer = new Offre(tutor, tutor.getEntreprise(), validated.program(), details);
        return offers.saveOffer(offer);
    }

    public Offre modifierBrouillon(Authentication actor, UUID offerId, OffreCommand command) {
        User tutor = requireTutor(actor);
        Offre offer = requireOfferForCompany(tutor, offerId);
        ValidatedOffer validated = validate(command);
        try {
            offer.modifier(validated.title(), validated.description(), validated.program(),
                    validated.duration(), validated.location(), validated.positions());
        } catch (IllegalStateException exception) {
            throw new TransitionOffreInterditeException(exception.getMessage(), exception);
        }
        return offers.saveOffer(offer);
    }

    public Offre soumettreBrouillon(Authentication actor, UUID offerId) {
        User tutor = requireTutor(actor);
        Offre offer = requireOfferForCompany(tutor, offerId);
        try {
            offer.soumettre(tutor, Instant.now());
        } catch (IllegalStateException exception) {
            throw new TransitionOffreInterditeException(exception.getMessage(), exception);
        }
        return offers.saveOffer(offer);
    }

    @Transactional(readOnly = true)
    public Offre obtenirOffre(Authentication actor, UUID offerId) {
        return requireOfferForCompany(requireTutor(actor), offerId);
    }

    @Transactional(readOnly = true)
    public List<Offre> listerOffres(Authentication actor) {
        User tutor = requireTutor(actor);
        if (tutor.getEntreprise() == null) {
            throw denied();
        }
        return offers.findOffersByCompanyId(tutor.getEntreprise().getIdentifiant());
    }

    @Transactional(readOnly = true)
    public List<Filiere> filieresCiblables(Authentication actor) {
        requireTutor(actor);
        return offers.findAllFilieres();
    }

    private ValidatedOffer validate(OffreCommand command) {
        if (command == null) {
            throw invalid("Les informations de l’offre sont obligatoires.");
        }
        String title = required(command.titre(), "Le titre est obligatoire.");
        String description = required(command.description(), "La description est obligatoire.");
        String programId = required(command.filiereCiblee(), "La filière ciblée est obligatoire.");
        String location = required(command.lieu(), "Le lieu est obligatoire.");
        withinLength(title, 160, "Le titre ne peut pas dépasser 160 caractères.");
        withinLength(description, 4000, "La description ne peut pas dépasser 4000 caractères.");
        withinLength(location, 160, "Le lieu ne peut pas dépasser 160 caractères.");
        if (command.dureeSemaines() == null) {
            throw invalid("La durée en semaines est obligatoire.");
        }
        if (command.nombrePostes() == null) {
            throw invalid("Le nombre de postes est obligatoire.");
        }
        Filiere program = offers.findFiliereById(programId)
                .orElseThrow(() -> invalid("La filière ciblée est invalide."));
        return new ValidatedOffer(title, description, program, command.dureeSemaines(),
                location, command.nombrePostes());
    }

    private String required(String value, String message) {
        if (value == null || value.isBlank()) {
            throw invalid(message);
        }
        return value.trim();
    }

    private void withinLength(String value, int maximum, String message) {
        if (value.length() > maximum) {
            throw invalid(message);
        }
    }

    private User requireTutor(Authentication actor) {
        if (actor == null || !actor.isAuthenticated() || actor.getName() == null) {
            throw denied();
        }
        User user = offers.findUserByLogin(actor.getName()).orElseThrow(this::denied);
        if (user.getRole() != UserRole.TUTEUR) {
            throw denied();
        }
        return user;
    }

    private Offre requireOfferForCompany(User tutor, UUID offerId) {
        if (offerId == null || tutor.getEntreprise() == null) {
            throw denied();
        }
        Offre offer = offers.findOfferById(offerId).orElseThrow(this::denied);
        if (!offer.getEntreprise().getIdentifiant().equals(tutor.getEntreprise().getIdentifiant())) {
            throw denied();
        }
        return offer;
    }

    private IllegalArgumentException invalid(String message) {
        return new IllegalArgumentException(message);
    }

    private AccessDeniedException denied() {
        return new AccessDeniedException("Accès refusé.");
    }

    private record ValidatedOffer(String title, String description, Filiere program,
                                  Integer duration, String location, Integer positions) {
    }
}
