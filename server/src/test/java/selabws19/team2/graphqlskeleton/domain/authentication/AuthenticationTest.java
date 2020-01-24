package selabws19.team2.graphqlskeleton.domain.authentication;

import org.junit.Assert;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

@RunWith(SpringRunner.class)
@DirtiesContext
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class AuthenticationTest {
    @Autowired
    private AuthenticationService authenticationService;

    @Test
    public void authenticate() {
        AuthData success = authenticationService.authenticate("admin", "passwd");
        AuthData failedBadCredentials = authenticationService.authenticate("admin", "p");
        AuthData failedDisabled = authenticationService.authenticate("disabled_user", "passwd");

        Assert.assertTrue("success attribute of authdata should be true [success]", success.isSuccess());
        Assert.assertNotNull("access token should not be null [success]", success.getAccessToken());
        Assert.assertNotNull("refresh token should not be null [success]", success.getRefreshToken());
        Assert.assertFalse("success attribute of authdata should be false [bad credentials]", failedBadCredentials.isSuccess());
        Assert.assertNull("access token should be null  [bad credentials]", failedBadCredentials.getAccessToken());
        Assert.assertNull("refresh token should be null  [bad credentials]", failedBadCredentials.getRefreshToken());
        Assert.assertFalse("success attribute of authdata should be false  [disabled user]", failedDisabled.isSuccess());
        Assert.assertNull("access token should be null  [bad credentials]", failedDisabled.getAccessToken());
        Assert.assertNull("refresh token should be null  [bad credentials]", failedDisabled.getRefreshToken());
    }

    @Test
    public void refreshAccessToken() {

    }
}
