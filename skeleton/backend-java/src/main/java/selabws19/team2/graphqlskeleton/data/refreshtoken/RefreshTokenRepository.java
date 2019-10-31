package selabws19.team2.graphqlskeleton.data.refreshtoken;

import org.springframework.data.jpa.repository.JpaRepository;
import selabws19.team2.graphqlskeleton.data.user.User;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, String> {
    public RefreshToken findFirstByUser(User user);
    public RefreshToken findFirstByToken(String token);
    public boolean existsRefreshTokenByToken(String token);
    public boolean existsRefreshTokenByUser(User user);
}
