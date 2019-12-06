package selabws19.team2.graphqlskeleton.domain.authentication;

import com.coxautodev.graphql.tools.GraphQLMutationResolver;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import selabws19.team2.graphqlskeleton.domain.authentication.data.exception.RefreshTokenExpiredException;
import selabws19.team2.graphqlskeleton.domain.authentication.data.exception.RefreshTokenNonExistenceException;
import selabws19.team2.graphqlskeleton.domain.authentication.data.model.AuthData;
import selabws19.team2.graphqlskeleton.domain.authentication.data.model.AuthUser;
import selabws19.team2.graphqlskeleton.domain.authentication.data.model.RefreshTokenDomain;
import selabws19.team2.graphqlskeleton.domain.authentication.data.repository.AuthUserRepository;
import selabws19.team2.graphqlskeleton.domain.authentication.util.JWTAuthenticationUtil;
import selabws19.team2.graphqlskeleton.domain.authentication.util.RefreshTokenUtil;
import selabws19.team2.graphqlskeleton.domain.channelmanagement.ChannelUser;

/**
 * AuthenticationService bridges between persistence and graphql
 * @author Christopher Kelter
 * @version 1.1
 */
@Service
public class AuthenticationService implements GraphQLMutationResolver {
    final
    JWTAuthenticationUtil jwtAuthentication;

    private final RefreshTokenUtil refreshTokenService;

    private final AuthUserRepository authUserRepository;

    public AuthenticationService(JWTAuthenticationUtil jwtAuthentication, RefreshTokenUtil refreshTokenService, AuthUserRepository authUserRepository) {
        this.jwtAuthentication = jwtAuthentication;
        this.refreshTokenService = refreshTokenService;
        this.authUserRepository = authUserRepository;
    }


    public AuthData login(String username, String password) {
        try {
            String accessToken = jwtAuthentication.authenticateViaSpringSecurity(username, password);

            AuthUser user = authUserRepository.load(username);
            RefreshTokenDomain refreshToken = refreshTokenService.generateRefreshToken(user);
            return new AuthData(accessToken, refreshToken.getToken(), true);
        }

        catch (DisabledException | BadCredentialsException e) {
            return new AuthData(e.getMessage(), false);
        }
    }

    public AuthData refreshAccessToken(String token) {
        try {
            String accessToken = jwtAuthentication.generateNewAccessToken(token);
            return new AuthData(accessToken, token, true);
        }

        catch (RefreshTokenExpiredException | RefreshTokenNonExistenceException e) {
            return new AuthData(e.getMessage(), false);
        }
    }

    public AuthUser loadAuthenticated() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? authUserRepository.load(auth.getName()) : null;
    }
}
