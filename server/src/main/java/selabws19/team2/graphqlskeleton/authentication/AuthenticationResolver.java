package selabws19.team2.graphqlskeleton.authentication;

import com.coxautodev.graphql.tools.GraphQLMutationResolver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.domain.authentication.AuthenticationService;
import selabws19.team2.graphqlskeleton.domain.authentication.model.AuthData;

/**
 * AuthenticationResolver bridges between persistence and graphql
 * @author Christopher Kelter
 * @version 1.1
 */
@Component
public class AuthenticationResolver implements GraphQLMutationResolver {
    private final Logger logger = LoggerFactory.getLogger(AuthenticationResolver.class);
    private final AuthenticationService authenticationService;


    public AuthenticationResolver(
            AuthenticationService authenticationService
    ) {
        this.authenticationService = authenticationService;
    }

    public AuthData login(String username, String password) {
       return authenticationService.authenticate(username, password);
    }

    public AuthData refreshAccessToken(String token)  {
        return this.authenticationService.refreshAccessToken(token);
    }

}
