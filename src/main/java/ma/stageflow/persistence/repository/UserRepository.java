package ma.stageflow.persistence.repository;

import ma.stageflow.domain.user.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    @EntityGraph(attributePaths = {"filiere", "entreprise"})
    Optional<User> findByLogin(String login);
}
