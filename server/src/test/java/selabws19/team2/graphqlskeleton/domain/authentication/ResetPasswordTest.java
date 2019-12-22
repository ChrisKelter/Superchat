package selabws19.team2.graphqlskeleton.domain.authentication;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import selabws19.team2.graphqlskeleton.GraphqlSkeletonApplication;

@SpringBootTest(classes = GraphqlSkeletonApplication.class,
        webEnvironment= SpringBootTest.WebEnvironment.RANDOM_PORT)
public class ResetPasswordTest {

    @Autowired private AuthenticationService authenticationService;

    @Test
    public void initCreate() {
        authenticationService.initResetPassword("admin", null);
    }
}
