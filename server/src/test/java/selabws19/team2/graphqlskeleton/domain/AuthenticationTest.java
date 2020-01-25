package selabws19.team2.graphqlskeleton.domain;

import org.junit.Assert;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;
import selabws19.team2.graphqlskeleton.domain.authentication.AuthData;
import selabws19.team2.graphqlskeleton.domain.authentication.AuthenticationService;
import selabws19.team2.graphqlskeleton.domain.authentication.CaptchaUtil;
import selabws19.team2.graphqlskeleton.domain.user.UserDTO;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@DirtiesContext
public class AuthenticationTest {
    @Autowired
    private AuthenticationService authenticationService;

    @Autowired
    private CaptchaUtil captchaUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    public void authenticate() {
        AuthData success = authenticationService.authenticate("admin", "passwd");
        AuthData failedBadCredentials = authenticationService.authenticate("admin", "p");
        AuthData failedDisabled = authenticationService.authenticate("disabled_user", "passwd");

        Assert.assertTrue("AUTHENTICATE: success attribute of authdata should be true [success]", success.isSuccess());
        Assert.assertNotNull("AUTHENTICATE: access token should not be null [success]", success.getAccessToken());
        Assert.assertNotNull("AUTHENTICATE: refresh token should not be null [success]", success.getRefreshToken());
        Assert.assertFalse("AUTHENTICATE: success attribute of authdata should be false [bad credentials]", failedBadCredentials.isSuccess());
        Assert.assertNull("AUTHENTICATE: access token should be null  [bad credentials]", failedBadCredentials.getAccessToken());
        Assert.assertNull("AUTHENTICATE: refresh token should be null  [bad credentials]", failedBadCredentials.getRefreshToken());
        Assert.assertFalse("AUTHENTICATE: success attribute of authdata should be false  [disabled user]", failedDisabled.isSuccess());
        Assert.assertNull("AUTHENTICATE: access token should be null  [bad credentials]", failedDisabled.getAccessToken());
        Assert.assertNull("AUTHENTICATE: refresh token should be null  [bad credentials]", failedDisabled.getRefreshToken());
    }

    @Test
    public void refreshAccessToken() {
        AuthData success = authenticationService.refreshAccessToken("testRefreshToken");
        AuthData notExists = authenticationService.refreshAccessToken("token");
        AuthData expired = authenticationService.refreshAccessToken("testRefreshTokenExpired");

        Assert.assertTrue("REFRESH TOKEN: success attribute of authdata should be true [success]", success.isSuccess());
        Assert.assertNotNull("REFRESH TOKEN: access token should not be null [success]", success.getAccessToken());
        Assert.assertNotNull("REFRESH TOKEN: refresh token should not be null [success]", success.getRefreshToken());
        Assert.assertFalse("REFRESH TOKEN: success attribute of authdata should be false [notExist]", notExists.isSuccess());
        Assert.assertNull("REFRESH TOKEN: access token should be null  [notExist]", notExists.getAccessToken());
        Assert.assertNull("REFRESH TOKEN: refresh token should be null  [notExist]", notExists.getRefreshToken());
        Assert.assertFalse("REFRESH TOKEN: success attribute of authdata should be false  [expired]", expired.isSuccess());
        Assert.assertNull("REFRESH TOKEN: access token should be null  [expired]", expired.getAccessToken());
        Assert.assertNull("REFRESH TOKEN: refresh token should be null  [expired]", expired.getRefreshToken());
    }

    @Test
    @DirtiesContext
    public void initPasswordRestCreateFail() {
        boolean resultFailToken = authenticationService.initResetPassword("admin", null);
        Assert.assertFalse("Init reset password not possible if google recaptcha wrong", resultFailToken);
        resultFailToken = authenticationService.initResetPassword("doesnotExist", "TEST");
        Assert.assertFalse("Init reset password not possible if username does not exist", resultFailToken);
    }

    @Test
    @DirtiesContext
    public void initPasswordResetCreateSuccess() {
        Mockito.when(captchaUtil.validateToken("TEST")).thenReturn(true);   // mock the captchaUtilValidate Method to return true

        boolean resultSuccess = authenticationService.initResetPassword("admin", "TEST");
        Assert.assertTrue("Init reset password successful: username exists and recaptcha correct", resultSuccess);
    }

    @Test
    @WithMockUser("admin")
    @DirtiesContext
    public void resetPasswordFail() {
        UserDTO pastUser = authenticationService.loadAuthenticatedUser();

        boolean fail = authenticationService.resetPassword("test", "test");
        Assert.assertFalse("Password rest should fail", fail);
        UserDTO user = authenticationService.loadAuthenticatedUser();
        Assert.assertFalse("passwords should be different", passwordEncoder.matches("test", user.getPassword()));
        Assert.assertEquals("password before and after resetPassword should be equal", pastUser.getPassword(), user.getPassword());
    }

    @Test
    @WithMockUser("admin")
    @DirtiesContext
    public void resetPasswordSuccess() {
        UserDTO pastUser = authenticationService.loadAuthenticatedUser();

        boolean success = authenticationService.resetPassword("test", "testToken");
        Assert.assertTrue("Password rest should be successful", success);
        UserDTO user = authenticationService.loadAuthenticatedUser();
        Assert.assertTrue("old and new password should be equal", passwordEncoder.matches("test", user.getPassword()));
        Assert.assertFalse("password before and after resetPassword should not be equal", passwordEncoder.matches(pastUser.getPassword(), user.getPassword()));
    }

    @Test
    @DirtiesContext
    public void resetPasswordExists() {
        boolean fail = authenticationService.resetPasswordTokenExists("test");
        Assert.assertFalse("The token should not be valid", fail);
        boolean success = authenticationService.resetPasswordTokenExists("testToken");
        Assert.assertTrue("The token should be valid", success);
    }
}
