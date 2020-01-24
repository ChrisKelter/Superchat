package selabws19.team2.graphqlskeleton.domain.authentication;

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
import selabws19.team2.graphqlskeleton.domain.user.User;
import selabws19.team2.graphqlskeleton.domain.user.UserDTO;


@RunWith(SpringRunner.class)
@DirtiesContext
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class ResetPasswordTest {

    @Autowired
    private AuthenticationService authenticationService;

    @Autowired
    private CaptchaUtil captchaUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    public void initCreateFail() {
        boolean resultFailToken = authenticationService.initResetPassword("admin", null);
        Assert.assertFalse("Init reset password not possible if google recaptcha wrong", resultFailToken);
        resultFailToken = authenticationService.initResetPassword("doesnotExist", "TEST");
        Assert.assertFalse("Init reset password not possible if username does not exist", resultFailToken);
    }

    @Test
    public void initCreateSuccess() {
        Mockito.when(captchaUtil.validateToken("TEST")).thenReturn(true);   // mock the captchaUtilValidate Method to return true

        boolean resultSuccess = authenticationService.initResetPassword("admin", "TEST");
        Assert.assertTrue("Init reset password successful: username exists and recaptcha correct", resultSuccess);
    }

    @Test
    @WithMockUser("admin")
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
    public void resetPasswordSuccess() {
        UserDTO pastUser = authenticationService.loadAuthenticatedUser();

        boolean success = authenticationService.resetPassword("test", "testToken");
        Assert.assertTrue("Password rest should be successful", success);
        UserDTO user = authenticationService.loadAuthenticatedUser();
        Assert.assertTrue("old and new password should be equal", passwordEncoder.matches("test", user.getPassword()));
        Assert.assertFalse("password before and after resetPassword should not be equal", passwordEncoder.matches(pastUser.getPassword(), user.getPassword()));
    }

    @Test
    public void resetPasswordExists() {
        boolean fail = authenticationService.resetPasswordTokenExists("test");
        Assert.assertFalse("The token should not be valid", fail);
        boolean success = authenticationService.resetPasswordTokenExists("testToken");
        Assert.assertTrue("The token should be valid", success);
    }
}
