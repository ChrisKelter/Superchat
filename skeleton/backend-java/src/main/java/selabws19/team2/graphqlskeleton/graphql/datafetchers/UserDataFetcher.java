package selabws19.team2.graphqlskeleton.graphql.datafetchers;

import graphql.schema.DataFetcher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.data.user.UserService;

/**
 * UserDataFetcher retrieve data from user
 * @author Christopher Kelter
 */
@Component
public class UserDataFetcher {
    @Autowired
    private UserService userService;


    public DataFetcher getAuthUser = environment -> {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return userService.getUserByUsername(auth.getName());
    };

    public DataFetcher getUserByUsername = environment -> {
        String username = environment.getArgument("username");
        return userService.getUserByUsername(username);
    };
}
