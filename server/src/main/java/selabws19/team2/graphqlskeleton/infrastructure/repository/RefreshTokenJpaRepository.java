package selabws19.team2.graphqlskeleton.infrastructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import selabws19.team2.graphqlskeleton.infrastructure.model.RefreshToken;
import selabws19.team2.graphqlskeleton.infrastructure.model.User;

public interface RefreshTokenJpaRepository extends JpaRepository<RefreshToken, Long> {
    RefreshToken findFirstByUser(User user);
    RefreshToken findFirstByToken(String token);
    boolean existsRefreshTokenByToken(String token);
    boolean existsRefreshTokenByUser(User user);
}
