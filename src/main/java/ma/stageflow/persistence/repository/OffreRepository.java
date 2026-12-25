package ma.stageflow.persistence.repository;

import ma.stageflow.domain.offer.Offre;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OffreRepository extends JpaRepository<Offre, UUID> {
    @Override
    @EntityGraph(attributePaths = {"tuteurProprietaire", "entreprise", "filiereCiblee", "historiqueStatuts",
            "historiqueStatuts.auteur"})
    Optional<Offre> findById(UUID id);

    @EntityGraph(attributePaths = {"tuteurProprietaire", "entreprise", "filiereCiblee", "historiqueStatuts",
            "historiqueStatuts.auteur"})
    Optional<Offre> findWithWorkflowById(UUID id);

    @EntityGraph(attributePaths = {"tuteurProprietaire", "entreprise", "filiereCiblee"})
    List<Offre> findAllByEntreprise_IdentifiantOrderByTitreAsc(String companyId);
}
