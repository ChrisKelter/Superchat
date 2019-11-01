package selabws19.team2.graphqlskeleton.data.refreshtoken;

import org.springframework.data.jpa.repository.JpaRepository;
import selabws19.team2.graphqlskeleton.data.user.User;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    RefreshToken findFirstByUser(User user);
    RefreshToken findFirstByToken(String token);
    boolean existsRefreshTokenByToken(String token);
    boolean existsRefreshTokenByUser(User user);
}
