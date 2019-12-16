package selabws19.team2.graphqlskeleton.domain.authentication;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthUserRepository extends JpaRepository<AuthUser, String> {
    AuthUser findFirstByUsername(String username);
}
