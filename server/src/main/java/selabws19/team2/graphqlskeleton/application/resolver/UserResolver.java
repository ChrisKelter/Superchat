package selabws19.team2.graphqlskeleton.application.resolver;

import com.coxautodev.graphql.tools.GraphQLMutationResolver;
import com.coxautodev.graphql.tools.GraphQLQueryResolver;
import graphql.schema.DataFetchingEnvironment;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.domain.authentication.AuthenticationService;
import selabws19.team2.graphqlskeleton.domain.user.DepartmentDTO;
import selabws19.team2.graphqlskeleton.domain.user.UserDTO;
import selabws19.team2.graphqlskeleton.domain.user.UserService;

import javax.servlet.http.Part;
import java.util.List;

/**
 * Resolver to catch all mutations and queries form the schema especially of user operations and execute them
 * @author Christopher Kelter
 * @version 1.0
 */
@Component
public class UserResolver  implements GraphQLQueryResolver, GraphQLMutationResolver {
    private final UserService userService;
    private final AuthenticationService authenticationService;

    public UserResolver(
            UserService userService,
            AuthenticationService authenticationService) {
        this.userService = userService;
        this.authenticationService = authenticationService;
    }

    public UserDTO authUser() {
        return authenticationService.loadAuthenticatedUser();
    }

    public UserDTO userByUsername(String username) {
        return userService.load(username);
    }

    public List<UserDTO> allUsers() {
        return userService.loadAll();
    }

    public UserDTO createUser(UserDTO user, Part tmp, DataFetchingEnvironment env) {
        Part avatar = env.getArgument("avatar");
        return userService.createUser(user, avatar);
    }

    public UserDTO updateUser(UserDTO user, Part tmp, DataFetchingEnvironment env) {
        Part avatar = env.getArgument("avatar");
        return userService.updateUser(user, avatar);
    }

    public List<DepartmentDTO> allDepartments() {
        return userService.allDepartments();
    }

    public boolean deleteUser(String username) {
        return userService.delete(username);
    }

    public boolean updatePassword(String oldPassword, String newPassword) {
        return this.userService.updatePasswordOfCurrentUser(oldPassword, newPassword);
    }
}
