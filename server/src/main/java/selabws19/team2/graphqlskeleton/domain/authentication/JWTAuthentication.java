package selabws19.team2.graphqlskeleton.domain.authentication;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.domain.authentication.model.AuthUser;
import selabws19.team2.graphqlskeleton.domain.authentication.model.RefreshTokenDomain;
import selabws19.team2.graphqlskeleton.domain.authentication.repository.AuthUserRepository;
import selabws19.team2.graphqlskeleton.infrastructure.model.RefreshToken;
import selabws19.team2.graphqlskeleton.domain.authentication.exception.RefreshTokenExpiredException;
import selabws19.team2.graphqlskeleton.domain.authentication.exception.RefreshTokenNonExistenceException;
import selabws19.team2.graphqlskeleton.domain.authentication.util.JWTTokenUtil;
import selabws19.team2.graphqlskeleton.domain.authentication.util.RefreshTokenUtil;


/**
 * JWTAuthenticationController is responsible for the authentication and creating a JWT token
 * Using the Spring Authentication Manager to authenticate the username and password.
 * If the credentials are valid, a JWT token is created using the {@link JWTTokenUtil}
 * @author Christopher Kelter
 */
@Component
public class JWTAuthentication {
    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private RefreshTokenUtil refreshTokenService;

    @Autowired
    private JWTTokenUtil tokenUtil;

    @Autowired
    private AuthUserRepository authUserRepository;

    /**
     * Using the Spring Authentication Manager to authenticate the username and password.
     * Returns a new JWT if authentication was successful.
     * @param username for authentication
     * @param password for authentication
     * @return String
     * @throws DisabledException if user is disabled
     * @throws BadCredentialsException if username and / or password are wrong
     */
    public String authenticateViaSpringSecurity(String username, String password) throws DisabledException, BadCredentialsException {
        final Authentication authentication = authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken(username, password));

        // if authentication was successful update security context
        SecurityContextHolder.getContext().setAuthentication(authentication);

        //load user data
        AuthUser user = authUserRepository.load(username);
        return tokenUtil.generateToken(user);
    }

    /**
     * Using refreshToken to obtain and return a new JWT and
     * @param token to authenticate
     * @return String
     */
    public String generateNewAccessToken(String token) throws RefreshTokenExpiredException, RefreshTokenNonExistenceException {
        if (refreshTokenService.refreshTokenExists(token)) {
            RefreshTokenDomain refreshToken = refreshTokenService.load(token);
            if(!refreshTokenService.isTokenExpired(refreshToken)) {
                return tokenUtil.generateToken(refreshToken.getUser());
            }

            throw new RefreshTokenExpiredException("Refresh token is expired");
        }

        throw new RefreshTokenNonExistenceException("No Refresh token exists");
    }
}
