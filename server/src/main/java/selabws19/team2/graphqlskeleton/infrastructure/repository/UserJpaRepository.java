package selabws19.team2.graphqlskeleton.infrastructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import selabws19.team2.graphqlskeleton.infrastructure.model.User;

public interface UserJpaRepository extends JpaRepository<User, String> {
    User findFirstByUsername(String username);
    boolean existsByUsername(String username);
}
