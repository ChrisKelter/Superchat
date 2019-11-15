package selabws19.team2.graphqlskeleton.authentication;

import com.coxautodev.graphql.tools.GraphQLMutationResolver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.data.refreshtoken.RefreshToken;
import selabws19.team2.graphqlskeleton.data.refreshtoken.RefreshTokenExpiredException;
import selabws19.team2.graphqlskeleton.data.refreshtoken.RefreshTokenNonExistenceException;
import selabws19.team2.graphqlskeleton.data.refreshtoken.RefreshTokenService;
import selabws19.team2.graphqlskeleton.data.user.UserService;

/**
 * AuthenticationFetcher retrieves data for authentication
 * @author Christopher Kelter
 * @version 1.0
 */
@Component
public class AuthenticationResolver implements GraphQLMutationResolver {
    private final Logger logger = LoggerFactory.getLogger(AuthenticationResolver.class);
    private final JWTAuthentication authenticationController;
    private final RefreshTokenService refreshTokenService;
    private final UserService userService;

    public AuthenticationResolver(
            JWTAuthentication authenticationController,
            RefreshTokenService refreshTokenService,
            UserService userService) {
        this.authenticationController = authenticationController;
        this.refreshTokenService = refreshTokenService;
        this.userService = userService;
    }

    public AuthData login(String username, String password) {
        try {
            String accessToken = authenticationController.authenticateViaSpringSecurity(username, password);
            RefreshToken refreshToken = refreshTokenService.generateRefreshToken(userService.load(username));
            return new AuthData(accessToken, refreshToken.getToken(), true);
        }

        catch (DisabledException e) {
            return new AuthData("user is disabled", false);
        }

        catch (BadCredentialsException e) {
            return new AuthData("bad credentials", false);
        }
    }

    public AuthData refreshAccessToken(String token) {
        try {
            String accessToken = authenticationController.generateNewAccessToken(token);
            return new AuthData(accessToken, token, true);
        }

        catch (RefreshTokenExpiredException | RefreshTokenNonExistenceException e) {
            logger.error(e.getMessage());
            return new AuthData(e.getMessage(), false);
        }
    }
}
