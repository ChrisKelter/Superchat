package selabws19.team2.graphqlskeleton.domain.authentication;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import selabws19.team2.graphqlskeleton.domain.authentication.exception.RefreshTokenExpiredException;
import selabws19.team2.graphqlskeleton.domain.authentication.exception.RefreshTokenNonExistenceException;
import selabws19.team2.graphqlskeleton.domain.email.Email;
import selabws19.team2.graphqlskeleton.domain.email.EmailService;
import selabws19.team2.graphqlskeleton.domain.log.LogEvent;
import selabws19.team2.graphqlskeleton.domain.log.LogService;
import selabws19.team2.graphqlskeleton.domain.user.UserDTO;
import selabws19.team2.graphqlskeleton.domain.user.UserService;

import javax.mail.MessagingException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * AuthenticationService offers the methods of the Authentication Domain
 * @version 1.3
 * @author Christopher Kelter
 */
@Service
public class AuthenticationService {
    private UserService userService;
    private final AuthUserUtil authUserUtil;
    private final AuthenticationController authenticationController;
    private final RefreshTokenUtil refreshTokenUtil;
    private final PasswordResetUtil passwordResetUtil;
    private final EmailService emailService;
    private final CaptchaUtil captchaUtil;
    private final LogService logService;

    public AuthenticationService(@Lazy UserService userService,
                                 AuthUserUtil authUserutil,
                                 AuthenticationController authenticationController,
                                 RefreshTokenUtil refreshTokenUtil,
                                 PasswordResetUtil passwordResetUtil,
                                 EmailService emailService,
                                 CaptchaUtil captchaUtil,
                                 LogService logService) {
        this.userService = userService;
        this.authUserUtil = authUserutil;
        this.authenticationController = authenticationController;
        this.refreshTokenUtil = refreshTokenUtil;
        this.passwordResetUtil = passwordResetUtil;
        this.emailService = emailService;
        this.captchaUtil = captchaUtil;
        this.logService = logService;
    }

    @Value("${auth.password.rest.link}")
    private String passwordResetLink;

    /**
     * Saves the given User {@link UserDTO} as an {@link AuthUser}
     * @param userDTO to save
     */
    public void saveAuthUser(UserDTO userDTO) {
        AuthUser newUser = new AuthUser();
        newUser.setUsername(userDTO.getUsername());
        authUserUtil.save(newUser);
    }

    /**
     * Loads the authenticated User
     * @return {@link UserDTO} authenticated user object
     */
    public UserDTO loadAuthenticatedUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? userService.load(auth.getName()) : null;
    }

    /**
     * Initialize reset password and sends an email to the user if a user with the username exists and the captchaToken
     * is valid
     * @param username of user to reset password
     * @param captchaToken to check if valid
     * @return true if user with username exists and captchaToken is valid
     */
    public boolean initResetPassword(String username, String captchaToken) {
        authenticationController.authenticateForPasswordReset(username);
        AuthUser authUser = authUserUtil.load(username);
        if(authUser == null || !captchaUtil.validateToken(captchaToken)) {
            return false;
        } else {
            PasswordReset passwordReset = passwordResetUtil.generatePasswordReset(authUser);
            UserDTO userDTO = userService.load(passwordReset.getUser().getUsername());

            Email email = new Email();
            email.setAddressTo(userDTO.getEmail());
            email.setSubject("Password recovery");
            email.setContent(generatePassportResetMail(userDTO, passwordReset.getToken()));

            try {
                emailService.send(email);
                logService.log(username, LogEvent.PASSWORD_RESET, "requested password reset email");
                return true;
            } catch (MessagingException e) {
                return false;
            }
        }
    }

    /**
     * Sets the password of the user if the resetToken is valid
     * Deletes the resetToken if password change was successful
     * @param password new password
     * @param resetToken of user to reset password
     * @return true if password successfully changed
     */
    public boolean resetPassword(String password, String resetToken) {
        if(resetPasswordTokenExists(resetToken)) {
            PasswordReset passwordReset = passwordResetUtil.load(resetToken);
            authenticationController.authenticateForPasswordReset(passwordReset.getUser().getUsername());
            userService.updatePassword(passwordReset.getUser().getUsername(), password);
            logService.log(passwordReset.getUser().getUsername(), LogEvent.PASSWORD_RESET, "reset his password");
            passwordResetUtil.delete(passwordReset);
            return true;
        }
        return false;
    }

    /**
     * Checks if a valid {@link PasswordReset} rest token exists
     * @param token to check
     * @return true if token exists and has not been expired
     */
    public boolean resetPasswordTokenExists(String token) {
        PasswordReset passwordReset = passwordResetUtil.load(token);
        return passwordReset != null && !passwordResetUtil.expired(passwordReset);
    }

    /**
     * Authenticates a user with given the given username and password
     * if the authentication was successful a refresh and JWT will be generated and returned
     * as {@link AuthData}
     * @param username of user to authenticate
     * @param password of user to authenticate
     * @return {@link AuthData} and the success attribute will be set to true if authentication failed. If the authentication
     * failed the error message will be available in the attribute message
     */
    public AuthData authenticate(String username, String password) {
        try {
            String accessToken = authenticationController.authenticateViaSpringSecurity(username, password);

            AuthUser user = authUserUtil.load(username);
            RefreshToken refreshToken = refreshTokenUtil.generateRefreshToken(user);
            logService.log(username, LogEvent.LOGIN, "logged in");
            return new AuthData(accessToken, refreshToken.getToken(), true);
        }

        catch (DisabledException | BadCredentialsException e) {
            return new AuthData(e.getMessage(), false);
        }
    }

    /**
     * Creates a new JWT accessToken of the given refreshtoken is valid
     * @param token refreshtoken for refreshing the accesstoken
     * @return {@link AuthData} containing information if refresh was successful and the new accesstoken
     */
    public AuthData refreshAccessToken(String token) {
        try {
            String accessToken = authenticationController.generateNewAccessToken(token);
            return new AuthData(accessToken, token, true);
        }

        catch (RefreshTokenExpiredException | RefreshTokenNonExistenceException e) {
            return new AuthData(e.getMessage(), false);
        }
    }

    /**
     * Creates the mail text to reset the password
     * @param userDTO {@link UserDTO} user of password to reset
     * @param token for resetting the password
     * @return String mail text
     */
    private String generatePassportResetMail(UserDTO userDTO, String token) {
        String link = null;
        try {
            link = passwordResetLink + URLEncoder.encode(token, StandardCharsets.UTF_8.toString());
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        return "Dear Mrs./Mr. " + userDTO.getFirstName() + " " + userDTO.getLastName() + "!<br><br>" +
                "The link to reset your password is:<br>" +
                "<a href=" + link + ">" + link + "</a><br><br>" +
                "If you don't want to reset your password, ignore this email!<br><br>" +
                "Kind regards.<br><br>Please do not answer to this email, it has been created automatically";
    }
}
