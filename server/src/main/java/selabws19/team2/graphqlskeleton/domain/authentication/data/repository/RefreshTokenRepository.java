package selabws19.team2.graphqlskeleton.domain.authentication.data.repository;

import org.springframework.stereotype.Repository;
import selabws19.team2.graphqlskeleton.domain.ModelFactory;
import selabws19.team2.graphqlskeleton.domain.authentication.data.model.AuthUser;
import selabws19.team2.graphqlskeleton.domain.authentication.data.model.RefreshTokenDomain;
import selabws19.team2.graphqlskeleton.infrastructure.model.RefreshToken;
import selabws19.team2.graphqlskeleton.infrastructure.model.User;
import selabws19.team2.graphqlskeleton.infrastructure.repository.RefreshTokenJpaRepository;

@Repository
public class RefreshTokenRepository {
    private final RefreshTokenJpaRepository refreshTokenJpaRepository;
    private final ModelFactory modelFactory;

    public RefreshTokenRepository(
            RefreshTokenJpaRepository refreshTokenJpaRepository,
            ModelFactory modelFactory) {
        this.refreshTokenJpaRepository = refreshTokenJpaRepository;
        this.modelFactory = modelFactory;
    }

    public RefreshTokenDomain load(String token) {
        RefreshToken tmp = refreshTokenJpaRepository.findFirstByToken(token);
        return modelFactory.create(tmp, RefreshTokenDomain.class);
    }

    public RefreshTokenDomain load(AuthUser authUser) {
        User infUser = modelFactory.create(authUser, User.class);

        RefreshToken tmp = refreshTokenJpaRepository.findFirstByUser(infUser);
        return modelFactory.create(tmp, RefreshTokenDomain.class);
    }

    public boolean refreshTokenExists(String token) {
        return refreshTokenJpaRepository.existsRefreshTokenByToken(token);
    }

    public boolean refreshTokenExists(AuthUser authUser) {
        User infUser = modelFactory.create(authUser, User.class);

        return refreshTokenJpaRepository.existsRefreshTokenByUser(infUser);
    }

    public RefreshTokenDomain save(RefreshTokenDomain refreshTokenDomain) {
        RefreshToken infRefreshToken = modelFactory.create(refreshTokenDomain, RefreshToken.class);

        infRefreshToken = refreshTokenJpaRepository.save(infRefreshToken);
        return modelFactory.create(infRefreshToken, RefreshTokenDomain.class);
    }

    public void delete(RefreshTokenDomain refreshTokenDomain) {
        RefreshToken infRefreshToken = modelFactory.create(refreshTokenDomain, RefreshToken.class);
        refreshTokenJpaRepository.delete(infRefreshToken);
    }
}
