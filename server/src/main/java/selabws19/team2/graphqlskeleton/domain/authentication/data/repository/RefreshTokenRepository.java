package selabws19.team2.graphqlskeleton.domain.authentication.data.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import selabws19.team2.graphqlskeleton.domain.authentication.data.factory.RefreshTokenFactory;
import selabws19.team2.graphqlskeleton.domain.authentication.data.factory.UserFactory;
import selabws19.team2.graphqlskeleton.domain.authentication.data.model.AuthUser;
import selabws19.team2.graphqlskeleton.domain.authentication.data.model.RefreshTokenDomain;
import selabws19.team2.graphqlskeleton.infrastructure.model.RefreshToken;
import selabws19.team2.graphqlskeleton.infrastructure.model.User;
import selabws19.team2.graphqlskeleton.infrastructure.repository.RefreshTokenJpaRepository;

@Repository
public class RefreshTokenRepository {
    @Autowired
    private RefreshTokenJpaRepository refreshTokenJpaRepository;

    @Autowired
    private UserFactory userFactory;

    @Autowired
    private RefreshTokenFactory refreshTokenFactory;

    public RefreshTokenDomain load(String token) {
        RefreshToken tmp = refreshTokenJpaRepository.findFirstByToken(token);
        return refreshTokenFactory.create(tmp);
    }

    public RefreshTokenDomain load(AuthUser authUser) {
        User infUser = userFactory.createUser(authUser);

        RefreshToken tmp = refreshTokenJpaRepository.findFirstByUser(infUser);
        return refreshTokenFactory.create(tmp);
    }

    public boolean refreshTokenExists(String token) {
        return refreshTokenJpaRepository.existsRefreshTokenByToken(token);
    }

    public boolean refreshTokenExists(AuthUser authUser) {
        User infUser = userFactory.createUser(authUser);

        return refreshTokenJpaRepository.existsRefreshTokenByUser(infUser);
    }

    public RefreshTokenDomain save(RefreshTokenDomain refreshTokenDomain) {
        RefreshToken infRefreshToken = refreshTokenFactory.create(refreshTokenDomain);

        infRefreshToken = refreshTokenJpaRepository.save(infRefreshToken);
        return refreshTokenFactory.create(infRefreshToken);
    }

    public void delete(RefreshTokenDomain refreshTokenDomain) {
        RefreshToken infRefreshToken = refreshTokenFactory.create(refreshTokenDomain);
        refreshTokenJpaRepository.delete(infRefreshToken);
    }
}
