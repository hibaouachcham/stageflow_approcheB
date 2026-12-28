package ma.stageflow.application.service;

import ma.stageflow.application.error.TransitionOffreInterditeException;
import ma.stageflow.application.port.OffreWorkflowRepository;
import ma.stageflow.domain.offer.Offre;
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
public class OffreExamenService {
    private final OffreWorkflowRepository offers;
    private final AccessScopeService accessScope;

    public OffreExamenService(OffreWorkflowRepository offers, AccessScopeService accessScope) {
        this.offers = offers;
        this.accessScope = accessScope;
    }

    @Transactional(readOnly = true)
    public List<Offre> listerOffresSoumises(Authentication actor) {
        User manager = requireManager(actor);
        return offers.findSubmittedOffersByProgramId(manager.getFiliere().getIdentifiant());
    }

    public Offre publier(Authentication actor, UUID offerId) {
        User manager = requireManagerForOffer(actor, offerId);
        Offre offer = requireOffer(offerId);
        try {
            offer.publier(manager, Instant.now());
        } catch (IllegalStateException exception) {
            throw new TransitionOffreInterditeException(exception.getMessage(), exception);
        }
        offers.saveOffer(offer);
        return offer;
    }

    public Offre refuser(Authentication actor, UUID offerId, String motifRefus) {
        User manager = requireManagerForOffer(actor, offerId);
        Offre offer = requireOffer(offerId);
        try {
            offer.refuser(manager, Instant.now(), motifRefus);
        } catch (IllegalStateException exception) {
            throw new TransitionOffreInterditeException(exception.getMessage(), exception);
        }
        offers.saveOffer(offer);
        return offer;
    }

    private User requireManagerForOffer(Authentication actor, UUID offerId) {
        if (offerId == null) {
            throw denied();
        }
        accessScope.requireManagerOffer(actor, offerId.toString());
        return requireManagerAccount(actor);
    }

    private User requireManager(Authentication actor) {
        User manager = requireManagerAccount(actor);
        if (manager.getFiliere() == null) {
            throw denied();
        }
        return manager;
    }

    private User requireManagerAccount(Authentication actor) {
        if (actor == null || !actor.isAuthenticated() || actor.getName() == null) {
            throw denied();
        }
        User manager = offers.findUserByLogin(actor.getName()).orElseThrow(this::denied);
        if (manager.getRole() != UserRole.RESPONSABLE) {
            throw denied();
        }
        return manager;
    }

    private Offre requireOffer(UUID offerId) {
        return offers.findOfferById(offerId).orElseThrow(this::denied);
    }

    private AccessDeniedException denied() {
        return new AccessDeniedException("Accès refusé.");
    }
}
