package ma.stageflow.persistence.repository;

import ma.stageflow.domain.candidature.Candidature;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CandidatureRepository extends JpaRepository<Candidature, UUID> {
}
