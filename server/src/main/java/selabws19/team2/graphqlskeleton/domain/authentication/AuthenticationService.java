package selabws19.team2.graphqlskeleton.domain.authentication;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import selabws19.team2.graphqlskeleton.application.model.AuthDataDTO;
import selabws19.team2.graphqlskeleton.application.model.UserDTO;
import selabws19.team2.graphqlskeleton.domain.ModelFactory;
import selabws19.team2.graphqlskeleton.domain.authentication.data.exception.RefreshTokenExpiredException;
import selabws19.team2.graphqlskeleton.domain.authentication.data.exception.RefreshTokenNonExistenceException;
import selabws19.team2.graphqlskeleton.domain.authentication.data.model.AuthData;
import selabws19.team2.graphqlskeleton.domain.authentication.data.model.AuthUser;
import selabws19.team2.graphqlskeleton.domain.authentication.data.model.PasswordResetDomain;
import selabws19.team2.graphqlskeleton.domain.authentication.data.model.RefreshTokenDomain;
import selabws19.team2.graphqlskeleton.domain.authentication.data.repository.AuthUserRepository;
import selabws19.team2.graphqlskeleton.domain.authentication.util.JWTAuthenticationUtil;
import selabws19.team2.graphqlskeleton.domain.authentication.util.PasswordResetUtil;
import selabws19.team2.graphqlskeleton.domain.authentication.util.RefreshTokenUtil;
import selabws19.team2.graphqlskeleton.domain.user.UserService;

/**
 * AuthenticationService bridges between Authentication domain and the application layer
 * @author Christopher Kelter
 * @version 2.0
 */
@Service
public class AuthenticationService {
    private final JWTAuthenticationUtil jwtAuthentication;
    private final RefreshTokenUtil refreshTokenService;
    private final PasswordResetUtil passwordResetUtil;
    private final AuthUserRepository authUserRepository;
    private final ModelFactory modelFactory;

    public AuthenticationService(
            JWTAuthenticationUtil jwtAuthentication,
            RefreshTokenUtil refreshTokenService,
            PasswordResetUtil passwordResetUtil,
            AuthUserRepository authUserRepository,
            ModelFactory modelFactory) {
        this.jwtAuthentication = jwtAuthentication;
        this.refreshTokenService = refreshTokenService;
        this.passwordResetUtil = passwordResetUtil;
        this.authUserRepository = authUserRepository;
        this.modelFactory = modelFactory;
    }


    public AuthDataDTO authenticate(String username, String password) {
        AuthData data;
        try {
            String accessToken = jwtAuthentication.authenticateViaSpringSecurity(username, password);

            AuthUser user = authUserRepository.load(username);
            RefreshTokenDomain refreshToken = refreshTokenService.generateRefreshToken(user);
            data = new AuthData(accessToken, refreshToken.getToken(), true);
        }

        catch (DisabledException | BadCredentialsException e) {
            data =  new AuthData(e.getMessage(), false);
        }

        return modelFactory.create(data, AuthDataDTO.class);
    }

    public AuthDataDTO refreshAccessToken(String token) {
        AuthData data;
        try {
            String accessToken = jwtAuthentication.generateNewAccessToken(token);
            data = new AuthData(accessToken, token, true);
        }

        catch (RefreshTokenExpiredException | RefreshTokenNonExistenceException e) {
            data =  new AuthData(e.getMessage(), false);
        }
        return modelFactory.create(data, AuthDataDTO.class);
    }

    public UserDTO loadAuthenticated() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        AuthUser user = auth != null ? authUserRepository.load(auth.getName()) : null;
        return modelFactory.create(user, UserDTO.class);
    }

    public boolean initResetPassword(String username) {
        AuthUser authUser = authUserRepository.load(username);
        if(authUser == null) {
            return false;
        } else {
            PasswordResetDomain passwordResetDomain = passwordResetUtil.generatePasswordReset(authUser);
            return true;
        }
    }

    public boolean resetPassword(String username, String password, String token) {
        return false;
    }
}
