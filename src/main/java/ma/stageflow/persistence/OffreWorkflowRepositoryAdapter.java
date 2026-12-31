package ma.stageflow.persistence;

import ma.stageflow.application.port.OffreWorkflowRepository;
import ma.stageflow.domain.filiere.Filiere;
import ma.stageflow.domain.offer.Offre;
import ma.stageflow.domain.offer.StatutOffre;
import ma.stageflow.domain.user.User;
import ma.stageflow.persistence.repository.FiliereRepository;
import ma.stageflow.persistence.repository.OffreRepository;
import ma.stageflow.persistence.repository.UserRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Transactional(readOnly = true)
public class OffreWorkflowRepositoryAdapter implements OffreWorkflowRepository {
    private final UserRepository users;
    private final FiliereRepository filieres;
    private final OffreRepository offers;

    public OffreWorkflowRepositoryAdapter(UserRepository users, FiliereRepository filieres,
                                          OffreRepository offers) {
        this.users = users;
        this.filieres = filieres;
        this.offers = offers;
    }

    @Override
    public Optional<User> findUserByLogin(String login) {
        return users.findByLogin(login);
    }

    @Override
    public Optional<Filiere> findFiliereById(String id) {
        return filieres.findById(id);
    }

    @Override
    public List<Filiere> findAllFilieres() {
        return filieres.findAll();
    }

    @Override
    public Optional<Offre> findOfferById(UUID id) {
        return offers.findWithWorkflowById(id);
    }

    @Override
    public List<Offre> findOffersByCompanyId(String companyId) {
        return offers.findAllByEntreprise_IdentifiantOrderByTitreAsc(companyId);
    }

    @Override
    public List<Offre> findSubmittedOffersByProgramId(String programId) {
        return offers.findAllByFiliereCiblee_IdentifiantAndStatutOrderByTitreAsc(
                programId, StatutOffre.SOUMISE);
    }

    @Override
    public List<Offre> findPublishedOffersByProgramIdAndFilters(String programId,
                                                                 String keyword,
                                                                 String location) {
        return offers.searchPublishedOffers(programId, StatutOffre.PUBLIEE,
                escapeLikeLiteral(keyword), escapeLikeLiteral(location));
    }

    private String escapeLikeLiteral(String value) {
        if (value == null) {
            return null;
        }
        return value.replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");
    }

    @Override
    @Transactional
    public Offre saveOffer(Offre offer) {
        return offers.save(offer);
    }
}
