package selabws19.team2.graphqlskeleton.domain.authentication;

import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit4.SpringRunner;


@RunWith(SpringRunner.class)
@DirtiesContext
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class ResetPasswordTest {

    @Autowired private AuthenticationService authenticationService;

    @Test
    public void initCreate() {
        authenticationService.initResetPassword("admin", null);
    }
}
