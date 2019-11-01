package selabws19.team2.graphqlskeleton.graphql.datafetchers;

import graphql.schema.DataFetcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.data.user.User;
import selabws19.team2.graphqlskeleton.data.user.UserRole;
import selabws19.team2.graphqlskeleton.data.user.UserService;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * UserDataFetcher retrieve data from user
 *
 * @author Christopher Kelter
 */
@Component
public class UserDataFetcher {
    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private final Logger logger = LoggerFactory.getLogger(UserDataFetcher.class);


    public DataFetcher getAuthUser = environment -> {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return userService.load(auth.getName());
    };

    public DataFetcher getUserByUsername = environment -> {
        String username = environment.getArgument("username");
        return userService.load(username);
    };

    public DataFetcher getAllUsers = environment -> {
        return userService.getAllUsers();
    };

    public DataFetcher createUser = environment -> {
        logger.info("create user");

        Map<String, Object> data = environment.getArgument("input");
        String username = (String) data.get("username");
        String firstName = (String) data.get("firstName");
        String lastName = (String) data.get("lastName");
        String password = (String) data.get("password");
        boolean enabled = (boolean) data.get("enabled");
        List<String> roles = (List<String>) data.get("roles");

        if (!userService.usernameExists(username)) {
            User createUser = new User();
            createUser.setUsername(username);
            createUser.setFirstName(firstName);
            createUser.setLastName(lastName);
            createUser.setPassword(passwordEncoder.encode(password));
            createUser.setEnabled(enabled);

            // sets the roles for user and saves in database
            logger.info("new user created with username " + username);
            return userService.setRoles(createUser, roles);
        } else {
            logger.info("user already existed");
            return null;    //username already exists
        }
    };

    public DataFetcher updateUser = environment -> {
        Map<String, Object> data = environment.getArgument("input");
        String username = (String) data.get("username");
        String password = (String) data.get("password");
        String firstName = (String) data.get("firstName");
        String lastName = (String) data.get("lastName");
        boolean enabled = (boolean) data.get("enabled");
        List<String> roles = (List<String>) data.get("roles");

        if (userService.usernameExists(username)) {
            User updateUser = userService.load(username);
            updateUser.setFirstName(firstName);
            updateUser.setLastName(lastName);
            updateUser.setEnabled(enabled);
            if (!(password == null || password.equals("null") || password.isEmpty())) {
                updateUser.setPassword(passwordEncoder.encode(password));
            }

            User savedUser = userService.save(updateUser);
            try {
                return userService.setRoles(savedUser, roles);
            } catch (AccessDeniedException e) {
                return savedUser;   //save user without updated roles
            }
        } else {
            return null;    //user does not exist
        }
    };

    public DataFetcher deleteUser = environment -> {
        String username = environment.getArgument("username");
        User user = userService.load(username);
        try {
            userService.delete(user);
            return true;
        } catch (AccessDeniedException e) {
            return false;   //tried do delete own user
        }
    };

}
