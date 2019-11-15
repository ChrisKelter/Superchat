package selabws19.team2.graphqlskeleton.graphql;

import com.coxautodev.graphql.tools.GraphQLMutationResolver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.authentication.AuthData;
import selabws19.team2.graphqlskeleton.authentication.AuthenticationController;
import selabws19.team2.graphqlskeleton.data.channel.Channel;
import selabws19.team2.graphqlskeleton.data.user.User;
import selabws19.team2.graphqlskeleton.data.user.UserController;

@Component
public class MutationResolver implements GraphQLMutationResolver {
    @Autowired
    private AuthenticationController authenticationController;
    @Autowired
    private UserController userController;

    public AuthData login(String username, String password) {
        return this.authenticationController.doLogin(username, password);
    }

    public AuthData refreshAccessToken(String refreshToken) {
        return this.authenticationController.doRefreshAccessToken(refreshToken);
    }

    public User createUser(User user) {
        return this.userController.createUser(user);
    }

    public User updateUser(User user) {
        return this.userController.updateUser(user);
    }

    public boolean deleteUser(String username) {
        return this.userController.deleteUser(username);
    }

    public Channel createChannel(Channel channel) {
        // TODO
        return null;
    }

    public Channel updateChannel(Channel channel) {
        // TODO
        return null;
    }

    public boolean deleteChannel(Object id) {
        // TODO: + edit id in signatur
        return false;
    }
}
