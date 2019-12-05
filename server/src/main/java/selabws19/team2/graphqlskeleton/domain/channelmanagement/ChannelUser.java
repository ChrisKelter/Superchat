package selabws19.team2.graphqlskeleton.domain.channelmanagement;

import selabws19.team2.graphqlskeleton.infrastructure.model.User;

public class ChannelUser {
    private String username;

    public static ChannelUser authenticated() {
        return null;
    }

    String getUsername() {
        return username;
    }
}
