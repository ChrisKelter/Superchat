package selabws19.team2.graphqlskeleton.graphql.datafetchers;

import graphql.schema.DataFetcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.authentication.AuthData;
import selabws19.team2.graphqlskeleton.authentication.JWTAuthenticationController;
import selabws19.team2.graphqlskeleton.data.refreshtoken.RefreshToken;
import selabws19.team2.graphqlskeleton.data.refreshtoken.RefreshTokenExpiredException;
import selabws19.team2.graphqlskeleton.data.refreshtoken.RefreshTokenNonExistenceException;
import selabws19.team2.graphqlskeleton.data.refreshtoken.RefreshTokenService;
import selabws19.team2.graphqlskeleton.data.user.UserService;

/**
 * AuthenticationFetcher retrieves data for authentication
 * @author Christopher Kelter
 */
@Component
public class AuthenticationFetcher {
    @Autowired
    private JWTAuthenticationController authenticationController;

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private UserService userService;

    private final Logger logger = LoggerFactory.getLogger(AuthenticationFetcher.class);

    public DataFetcher doLoginDataFetcher = environment -> {
        String username = environment.getArgument("username");
        String password = environment.getArgument("password");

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
    };

    public DataFetcher doRefreshAccessToken = environment -> {
        String token = environment.getArgument("refreshToken");

        try {
            String accessToken = authenticationController.generateNewAccessToken(token);
            return new AuthData(accessToken, token, true);
        }

        catch (RefreshTokenExpiredException | RefreshTokenNonExistenceException e) {
            logger.error(e.getMessage());
            return new AuthData(e.getMessage(), false);
        }
    };
}
