package selabws19.team2.graphqlskeleton.domain.channelmanagement;

import lombok.Getter;
import lombok.Setter;
import selabws19.team2.graphqlskeleton.infrastructure.model.UserRole;

import java.util.Objects;
import java.util.Set;

@Getter
@Setter
class ChannelUser {
    private String username;
    private String firstName;
    private String lastName;
    private Set<UserRole> roles;

    public boolean isEditor() {
        return roles.contains(UserRole.CHANNEL_EDITOR);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        ChannelUser that = (ChannelUser) o;

        return Objects.equals(getUsername(), that.getUsername());
    }

    @Override
    public int hashCode() {
        return getUsername() != null ? getUsername().hashCode() : 0;
    }
}
