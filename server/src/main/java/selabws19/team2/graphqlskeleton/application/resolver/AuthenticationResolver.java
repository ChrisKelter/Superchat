package selabws19.team2.graphqlskeleton.application.resolver;

import com.coxautodev.graphql.tools.GraphQLMutationResolver;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.domain.authentication.AuthData;
import selabws19.team2.graphqlskeleton.domain.authentication.AuthenticationService;

/**
 * Resolver to catch all mutations and queries form the schema especially of authentication operations and execute them
 * @author Christopher Kelter
 * @version 1.0
 */
@Component
public class AuthenticationResolver implements GraphQLMutationResolver {
    private final AuthenticationService authenticationService;

    public AuthenticationResolver(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    public AuthData login(String username, String password) {
        return authenticationService.authenticate(username, password);
    }

    public AuthData refreshAccessToken(String token) {
        return authenticationService.refreshAccessToken(token);
    }

    public boolean initResetPassword(String username, String captchaToken) {
        return authenticationService.initResetPassword(username, captchaToken);
    }

    public boolean resetPasswordTokenExists(String token) {
        return authenticationService.resetPasswordTokenExists(token);
    }

    public boolean resetPassword(String password, String resetToken) {
        return authenticationService.resetPassword(password, resetToken);
    }
}
