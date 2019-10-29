package selabws19.team2.graphqlskeleton.data.refreshtoken;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, String> {
    public RefreshToken findFirstByUsername(String username);
    public RefreshToken findFirstByToken(String token);
    public boolean existsRefreshTokenByToken(String token);
    public boolean existsRefreshTokenByUsername(String username);
}
