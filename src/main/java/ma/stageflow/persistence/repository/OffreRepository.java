package ma.stageflow.persistence.repository;

import ma.stageflow.domain.offer.Offre;
import ma.stageflow.domain.offer.StatutOffre;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OffreRepository extends JpaRepository<Offre, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select offer from Offre offer where offer.id = :id")
    Optional<Offre> findByIdForUpdate(@Param("id") UUID id);

    @Override
    @EntityGraph(attributePaths = {"tuteurProprietaire", "entreprise", "filiereCiblee", "historiqueStatuts",
            "historiqueStatuts.auteur"})
    Optional<Offre> findById(UUID id);

    @EntityGraph(attributePaths = {"tuteurProprietaire", "entreprise", "filiereCiblee", "historiqueStatuts",
            "historiqueStatuts.auteur"})
    Optional<Offre> findWithWorkflowById(UUID id);

    @EntityGraph(attributePaths = {"tuteurProprietaire", "entreprise", "filiereCiblee"})
    List<Offre> findAllByEntreprise_IdentifiantOrderByTitreAsc(String companyId);

    @EntityGraph(attributePaths = {"tuteurProprietaire", "entreprise", "filiereCiblee"})
    List<Offre> findAllByFiliereCiblee_IdentifiantAndStatutOrderByTitreAsc(
            String programId, StatutOffre status);

    @EntityGraph(attributePaths = {"tuteurProprietaire", "entreprise", "filiereCiblee"})
    @Query("""
            select offer from Offre offer
            where offer.filiereCiblee.identifiant = :programId
              and offer.statut = :status
              and (:keyword is null
                   or lower(offer.titre) like lower(concat('%', :keyword, '%')) escape '!'
                   or lower(offer.description) like lower(concat('%', :keyword, '%')) escape '!')
              and (:location is null
                   or lower(offer.lieu) like lower(concat('%', :location, '%')) escape '!')
            order by offer.titre asc
            """)
    List<Offre> searchPublishedOffers(@Param("programId") String programId,
                                      @Param("status") StatutOffre status,
                                      @Param("keyword") String keyword,
                                      @Param("location") String location);
}
