package ma.stageflow.persistence.repository;

import ma.stageflow.domain.candidature.Candidature;
import ma.stageflow.domain.candidature.StatutCandidature;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.UUID;

public interface CandidatureRepository extends JpaRepository<Candidature, UUID> {
    boolean existsByEtudiant_IdAndOffre_Id(UUID studentId, UUID offerId);

    long countByEtudiant_IdAndStatutIn(UUID studentId, Collection<StatutCandidature> statuses);
}
