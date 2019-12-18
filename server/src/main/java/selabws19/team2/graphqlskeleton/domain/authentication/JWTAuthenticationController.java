package selabws19.team2.graphqlskeleton.domain.authentication;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.domain.authentication.exception.RefreshTokenExpiredException;
import selabws19.team2.graphqlskeleton.domain.authentication.exception.RefreshTokenNonExistenceException;
import selabws19.team2.graphqlskeleton.domain.user.UserRole;
import selabws19.team2.graphqlskeleton.domain.user.UserService;
import selabws19.team2.graphqlskeleton.infrastructure.util.JWTTokenUtil;

import java.util.List;
import java.util.Set;


/**
 * JWTAuthenticationController is responsible for the authentication and creating a JWT token
 * Using the Spring Authentication Manager to authenticate the username and password.
 * If the credentials are valid, a JWT token is created using the {@link JWTTokenUtil}
 * @author Christopher Kelter
 */
@Component
class JWTAuthenticationController {
    private final AuthenticationManager authenticationManager;
    private final RefreshTokenUtil refreshTokenUtil;
    private final JWTTokenUtil tokenUtil;
    private final UserService userService;

    public JWTAuthenticationController(AuthenticationManager authenticationManager, RefreshTokenUtil refreshTokenUtil, JWTTokenUtil tokenUtil, UserService userService) {
        this.authenticationManager = authenticationManager;
        this.refreshTokenUtil = refreshTokenUtil;
        this.tokenUtil = tokenUtil;
        this.userService = userService;
    }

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

        Set<UserRole> roles = userService.loadRoles(username);
        return tokenUtil.generateToken(username, roles);
    }

    /**
     * Sets the security context for password reset
     * @param username of user to reset password
     */
    public void authenticateForPasswordReset(String username) {
        List<GrantedAuthority> grantedAuths = AuthorityUtils.commaSeparatedStringToAuthorityList("PW_RESET");
        Authentication auth = new UsernamePasswordAuthenticationToken(username, "reset", grantedAuths);
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    /**
     * Using refreshToken to obtain and return a new JWT
     * @param token to authenticate
     * @return String
     */
    public String generateNewAccessToken(String token) throws RefreshTokenExpiredException, RefreshTokenNonExistenceException {
        if (refreshTokenUtil.exists(token)) {
            RefreshToken refreshToken = refreshTokenUtil.load(token);
            if(!refreshTokenUtil.isTokenExpired(refreshToken)) {
                String username = refreshToken.getUser().getUsername();
                Set<UserRole> roles = userService.loadRoles(username);
                return tokenUtil.generateToken(username, roles);
            }

            throw new RefreshTokenExpiredException("Refresh token is expired");
        }

        throw new RefreshTokenNonExistenceException("No Refresh token exists");
    }
}
