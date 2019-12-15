package selabws19.team2.graphqlskeleton.domain2.user;

import org.springframework.data.jpa.repository.JpaRepository;
import selabws19.team2.graphqlskeleton.domain2.user.User;

public interface UserRepository extends JpaRepository<User, String> {
    User findFirstByUsername(String username);
    boolean existsByUsername(String username);
}
