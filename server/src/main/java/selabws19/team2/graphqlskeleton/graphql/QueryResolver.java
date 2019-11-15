package selabws19.team2.graphqlskeleton.graphql;

import com.coxautodev.graphql.tools.GraphQLQueryResolver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.data.channel.Channel;
import selabws19.team2.graphqlskeleton.data.user.User;
import selabws19.team2.graphqlskeleton.data.user.UserController;

import java.util.List;

@Component
public class QueryResolver implements GraphQLQueryResolver {
    @Autowired
    private UserController userController;

    public User authUser() {
        return this.userController.getAuthUser();
    }

    public User userByUsername(String username) {
        return this.userController.getUserByUsername(username);
    }

    public List<User> allUsers() {
        return this.userController.getAllUsers();
    }

    public Channel channelByName(String name) {
        // TODO
        return null;
    }

    public List<Channel> allChannels() {
        // TODO
        return null;
    }
}
