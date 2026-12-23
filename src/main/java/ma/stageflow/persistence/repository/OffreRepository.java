package ma.stageflow.persistence.repository;

import ma.stageflow.domain.offer.Offre;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface OffreRepository extends JpaRepository<Offre, UUID> {
}
