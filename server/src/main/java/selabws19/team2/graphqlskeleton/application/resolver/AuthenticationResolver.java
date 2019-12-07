package selabws19.team2.graphqlskeleton.application.resolver;

import com.coxautodev.graphql.tools.GraphQLMutationResolver;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.application.model.AuthDataDTO;
import selabws19.team2.graphqlskeleton.domain.authentication.AuthenticationService;

@Component
public class AuthenticationResolver implements GraphQLMutationResolver {
    private final AuthenticationService authenticationService;

    public AuthenticationResolver(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    public AuthDataDTO login(String username, String password) {
        return authenticationService.authenticate(username, password);
    }

    public AuthDataDTO refreshAccessToken(String token) {
        return authenticationService.refreshAccessToken(token);
    }

    public boolean initResetPassword(String username) {
        return authenticationService.initResetPassword(username);
    }

    public boolean resetPassword(String username, String password, String token) {
        return authenticationService.resetPassword(username, password, token);
    }
}
