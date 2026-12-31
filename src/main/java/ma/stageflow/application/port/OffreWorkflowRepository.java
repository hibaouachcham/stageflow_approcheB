package ma.stageflow.application.port;

import ma.stageflow.domain.filiere.Filiere;
import ma.stageflow.domain.offer.Offre;
import ma.stageflow.domain.user.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OffreWorkflowRepository {
    Optional<User> findUserByLogin(String login);

    Optional<Filiere> findFiliereById(String id);

    List<Filiere> findAllFilieres();

    Optional<Offre> findOfferById(UUID id);

    List<Offre> findOffersByCompanyId(String companyId);

    List<Offre> findSubmittedOffersByProgramId(String programId);

    List<Offre> findPublishedOffersByProgramIdAndFilters(String programId, String keyword, String location);

    Offre saveOffer(Offre offer);
}
