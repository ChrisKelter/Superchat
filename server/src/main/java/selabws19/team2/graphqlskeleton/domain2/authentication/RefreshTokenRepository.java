package selabws19.team2.graphqlskeleton.domain2.authentication;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    RefreshToken findFirstByUser(AuthUser user);
    RefreshToken findFirstByToken(String token);
    boolean existsRefreshTokenByToken(String token);
    boolean existsRefreshTokenByUser(AuthUser user);
}
