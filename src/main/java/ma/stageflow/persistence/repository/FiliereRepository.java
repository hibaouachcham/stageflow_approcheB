package ma.stageflow.persistence.repository;

import ma.stageflow.domain.filiere.Filiere;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FiliereRepository extends JpaRepository<Filiere, String> {
}
