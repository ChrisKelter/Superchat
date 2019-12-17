package selabws19.team2.graphqlskeleton.domain2.authentication;

import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import selabws19.team2.graphqlskeleton.application.model.AuthData;
import selabws19.team2.graphqlskeleton.application.model.UserDTO;
import selabws19.team2.graphqlskeleton.domain2.authentication.exception.RefreshTokenExpiredException;
import selabws19.team2.graphqlskeleton.domain2.authentication.exception.RefreshTokenNonExistenceException;
import selabws19.team2.graphqlskeleton.domain2.user.UserService;

@Service
public class AuthenticationService {
    private UserService userService;
    private final AuthUserUtil authUserUtil;
    private final JWTAuthenticationController authenticationController;
    private final RefreshTokenUtil refreshTokenUtil;
    private final PasswordResetUtil passwordResetUtil;

    public AuthenticationService(@Lazy UserService userService,
                                 AuthUserUtil authUserutil,
                                 JWTAuthenticationController authenticationController,
                                 RefreshTokenUtil refreshTokenUtil,
                                 PasswordResetUtil passwordResetUtil) {
        this.userService = userService;
        this.authUserUtil = authUserutil;
        this.authenticationController = authenticationController;
        this.refreshTokenUtil = refreshTokenUtil;
        this.passwordResetUtil = passwordResetUtil;
    }

    public void saveAuthUser(UserDTO userDTO) {
        AuthUser newUser = new AuthUser();
        newUser.setUsername(userDTO.getUsername());
        authUserUtil.save(newUser);
    }

    public UserDTO loadAuthenticatedUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? userService.load(auth.getName()) : null;
    }

    public boolean initResetPassword(String username) {
        AuthUser authUser = authUserUtil.load(username);
        if(authUser == null) {
            return false;
        } else {
            PasswordReset passwordReset = passwordResetUtil.generatePasswordReset(authUser);
            //TODO send mail
            return true;
        }
    }

    public boolean resetPassword(String username, String password, String token) {
        //TODO: logic
        return false;
    }

    public AuthData authenticate(String username, String password) {
        try {
            String accessToken = authenticationController.authenticateViaSpringSecurity(username, password);

            AuthUser user = authUserUtil.load(username);
            RefreshToken refreshToken = refreshTokenUtil.generateRefreshToken(user);
            return new AuthData(accessToken, refreshToken.getToken(), true);
        }

        catch (DisabledException | BadCredentialsException e) {
            return new AuthData(e.getMessage(), false);
        }
    }

    public AuthData refreshAccessToken(String token) {
        try {
            String accessToken = authenticationController.generateNewAccessToken(token);
            return new AuthData(accessToken, token, true);
        }

        catch (RefreshTokenExpiredException | RefreshTokenNonExistenceException e) {
            return new AuthData(e.getMessage(), false);
        }
    }
}
