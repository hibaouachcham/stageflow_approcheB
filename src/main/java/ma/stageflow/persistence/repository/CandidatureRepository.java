package ma.stageflow.persistence.repository;

import ma.stageflow.domain.candidature.Candidature;
import ma.stageflow.domain.candidature.StatutCandidature;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.UUID;

public interface CandidatureRepository extends JpaRepository<Candidature, UUID> {
    boolean existsByEtudiant_IdAndOffre_Id(UUID studentId, UUID offerId);

    long countByEtudiant_IdAndStatutIn(UUID studentId, Collection<StatutCandidature> statuses);

    long countByOffre_IdAndPosteAttribueTrue(UUID offreId);

    @EntityGraph(attributePaths = {"offre", "offre.entreprise"})
    java.util.List<Candidature> findAllByEtudiant_Id(UUID studentId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select candidature from Candidature candidature where candidature.id = :id")
    java.util.Optional<Candidature> findByIdForUpdate(@Param("id") UUID id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select candidature from Candidature candidature "
            + "where candidature.etudiant.id = :studentId and candidature.statut in :statuses "
            + "order by candidature.id")
    java.util.List<Candidature> findActiveByStudentIdForUpdate(
            @Param("studentId") UUID studentId, @Param("statuses") Collection<StatutCandidature> statuses);

    @EntityGraph(attributePaths = {"etudiant", "offre"})
    java.util.List<Candidature> findByOffre_Entreprise_Identifiant(String companyId);

    @EntityGraph(attributePaths = {"etudiant", "offre"})
    @Query("select candidature from Candidature candidature where candidature.id = :id")
    java.util.Optional<Candidature> findDetailById(@Param("id") UUID id);
}
