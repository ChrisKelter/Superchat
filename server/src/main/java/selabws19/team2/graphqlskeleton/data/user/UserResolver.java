package selabws19.team2.graphqlskeleton.data.user;

import com.coxautodev.graphql.tools.GraphQLMutationResolver;
import com.coxautodev.graphql.tools.GraphQLQueryResolver;
import graphql.schema.DataFetchingEnvironment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.data.StorageService;

import javax.servlet.http.Part;
import java.io.IOException;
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

    private final StorageService storageService;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    public UserResolver(
            UserService userService,
            PasswordEncoder passwordEncoder,
            StorageService storageService
    ) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.storageService = storageService;
    }

    public User authUser() {
        return userService.loadAuthenticated();
    }

    public User userByUsername(String username) {
        return userService.load(username);
    };

    public List<User> allUsers() {
        return new ArrayList<>(userService.getAllUsers());
    };

    public User createUser(User user, Part tmp, DataFetchingEnvironment env) {
        Part avatar = env.getArgument("avatar");
        System.out.println(avatar);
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

    public User updateUser(User user, Part tmp, DataFetchingEnvironment env) {
        Part avatar = env.getArgument("avatar");
        if (userService.usernameExists(user.getUsername())) {
            User updateUser = userService.load(user.getUsername());

            // save avatar if uploaded
            if(avatar != null) {
                try {
                    String fileName = storageService.store(avatar);
                    updateUser.setAvatar(fileName);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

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
