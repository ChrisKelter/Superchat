package selabws19.team2.graphqlskeleton.domain.user;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, String> {
    User findFirstByUsername(String username);
    boolean existsByUsername(String username);
}
