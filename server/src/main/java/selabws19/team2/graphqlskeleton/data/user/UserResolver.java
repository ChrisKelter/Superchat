package selabws19.team2.graphqlskeleton.data.user;

import com.coxautodev.graphql.tools.GraphQLMutationResolver;
import com.coxautodev.graphql.tools.GraphQLQueryResolver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * UserResolver bridges between persistence and graphql
 * @author Christopher Kelter
 * @version 1.1
 */
@Component
public class UserResolver implements GraphQLQueryResolver, GraphQLMutationResolver {
    private final Logger logger = LoggerFactory.getLogger(UserResolver.class);
    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public User authUser() {
        return userService.loadAuthenticated();
    }

    public User userByUsername(String username) {
        return userService.load(username);
    };

    public List<User> allUsers() {
        return new ArrayList<>(userService.getAllUsers());
    };

    public User createUser(User user) {
        if (!userService.usernameExists(user.getUsername())) {
            User createUser = new User();
            createUser.setUsername(user.getUsername());
            createUser.setFirstName(user.getFirstName());
            createUser.setLastName(user.getLastName());
            createUser.setPassword(passwordEncoder.encode(user.getPassword()));
            createUser.setEnabled(user.isEnabled());

            // sets the roles for user and saves in database
            logger.info("new user created with username " + user.getUsername());
            return userService.setRoles(createUser, user.getRoles());
        } else {
            logger.info("user already existed");
            return null;    //username already exists
        }
    };

    public User updateUser(User user) {
        if (userService.usernameExists(user.getUsername())) {
            User updateUser = userService.load(user.getUsername());
            updateUser.setFirstName(user.getFirstName());
            updateUser.setLastName(user.getLastName());
            updateUser.setEnabled(user.isEnabled());
            if (!(user.getPassword() == null || user.getPassword().equals("null") || user.getPassword().isEmpty())) {
                updateUser.setPassword(passwordEncoder.encode(user.getPassword()));
            }

            User savedUser = userService.save(updateUser);
            try {
                return userService.setRoles(savedUser, user.getRoles());
            } catch (AccessDeniedException e) {
                return savedUser;   //save user without updated roles
            }
        } else {
            return null;    //user does not exist
        }
    };

    public boolean deleteUser(String username) {
        User user = userService.load(username);
        try {
            userService.delete(user);
            return true;
        } catch (AccessDeniedException e) {
            return false;   //tried do delete own user
        }
    };
}
