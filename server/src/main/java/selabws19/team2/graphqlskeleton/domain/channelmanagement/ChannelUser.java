package selabws19.team2.graphqlskeleton.domain.channelmanagement;

import java.util.Objects;

public class ChannelUser {
    private String username;
    String getUsername() {
        return username;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        ChannelUser that = (ChannelUser) o;

        return Objects.equals(username, that.username);
    }

    @Override
    public int hashCode() {
        return username != null ? username.hashCode() : 0;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
