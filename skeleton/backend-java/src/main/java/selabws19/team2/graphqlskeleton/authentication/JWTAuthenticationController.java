package selabws19.team2.graphqlskeleton.authentication;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.data.refreshtoken.RefreshToken;
import selabws19.team2.graphqlskeleton.data.refreshtoken.RefreshTokenExpiredException;
import selabws19.team2.graphqlskeleton.data.refreshtoken.RefreshTokenNonExistenceException;
import selabws19.team2.graphqlskeleton.data.refreshtoken.RefreshTokenService;
import selabws19.team2.graphqlskeleton.data.user.User;
import selabws19.team2.graphqlskeleton.data.user.UserService;

import java.util.List;


/**
 * JWTAuthenticationController is responsible for the authentication and creating a JWT token
 * Using the Spring Authentication Manager to authenticate the username and password.
 * If the credentials are valid, a JWT token is created using the {@link JWTTokenUtil}
 * @author Christopher Kelter
 */
@Component
public class JWTAuthenticationController {
    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private JWTTokenUtil tokenUtil;

    @Autowired
    private UserService userService;

    @Autowired
    private FakeAuth fakeAuth;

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
        User user = userService.load(username);
        return tokenUtil.generateToken(user);
    }

    /**
     * Using refreshToken to obtain and return a new JWT and
     * @param token to authenticate
     * @return String
     */
    public String generateNewAccessToken(String token) throws RefreshTokenExpiredException, RefreshTokenNonExistenceException {
        if(refreshTokenService.refreshTokenExits(token)) {
            RefreshToken refreshToken = refreshTokenService.load(token);
            if(!refreshTokenService.isTokenExpired(refreshToken)) {
                fakeAuth.authViaFakeUser();
                User user = userService.load(refreshToken.getUsername());
                fakeAuth.resetAuth();
                return tokenUtil.generateToken(user);
            }

            throw new RefreshTokenExpiredException("Refresh token is expired");
        }

        throw new RefreshTokenNonExistenceException("No Refresh token exists");
    }
}
