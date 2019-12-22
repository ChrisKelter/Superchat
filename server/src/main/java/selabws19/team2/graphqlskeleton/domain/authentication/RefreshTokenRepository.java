package selabws19.team2.graphqlskeleton.domain.authentication;

import org.springframework.data.jpa.repository.JpaRepository;

interface RefreshTokenRepository extends JpaRepository<RefreshToken, String> {
    RefreshToken findFirstByUser(AuthUser user);
    RefreshToken findFirstByToken(String token);
    boolean existsRefreshTokenByToken(String token);
    boolean existsRefreshTokenByUser(AuthUser user);
}
