package ma.stageflow.persistence.repository;

import ma.stageflow.domain.entreprise.Entreprise;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EntrepriseRepository extends JpaRepository<Entreprise, String> {
}
