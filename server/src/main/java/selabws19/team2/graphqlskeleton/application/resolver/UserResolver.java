package selabws19.team2.graphqlskeleton.application.resolver;

import com.coxautodev.graphql.tools.GraphQLMutationResolver;
import com.coxautodev.graphql.tools.GraphQLQueryResolver;
import graphql.schema.DataFetchingEnvironment;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.application.model.DepartmentDTO;
import selabws19.team2.graphqlskeleton.application.model.UserDTO;
import selabws19.team2.graphqlskeleton.domain.authentication.AuthenticationService;
import selabws19.team2.graphqlskeleton.domain.user.UserService;

import javax.servlet.http.Part;
import java.util.List;

@Component
public class UserResolver  implements GraphQLQueryResolver, GraphQLMutationResolver {
    private final UserService userService;

    public UserResolver(
            UserService userService,
            AuthenticationService authenticationService) {
        this.userService = userService;
    }

    public UserDTO authUser() {
        return userService.loadAuthenticated();
    }

    public UserDTO userByUsername(String username) {
        return userService.userByUsername(username);
    }

    public List<UserDTO> allUsers() {
        return userService.allUsers();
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
        return userService.deleteUser(username);
    }
}
