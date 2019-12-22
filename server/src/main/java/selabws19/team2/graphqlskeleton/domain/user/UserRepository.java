package selabws19.team2.graphqlskeleton.domain.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Set;

interface UserRepository extends JpaRepository<User, String> {
    User findFirstByUsername(String username);
    boolean existsByUsername(String username);
}
