package selabws19.team2.graphqlskeleton.domain.messaging;

import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ResultCheckStyle;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import javax.persistence.*;
import java.util.HashSet;
import java.util.Set;

import static selabws19.team2.graphqlskeleton.domain.messaging.AuthUtil.isEditor;

/**
 * Represents a Channel in the MessagingDomain
 *
 * @author Oskar Neuhuber
 */
@Getter
@Setter
@Entity
@SQLDelete(sql = "UPDATE CHANNEL SET deleted = true WHERE id = ?", check = ResultCheckStyle.COUNT)
@Where(clause = "deleted = false")
class Channel extends AbstractChannel {
    private Boolean isPublic;
    private Boolean isBlocked;

    @ElementCollection(fetch = FetchType.EAGER)
    private Set<MessagingUser> moderators = new HashSet<>();

    @ElementCollection(fetch = FetchType.EAGER)
    private Set<MessagingUser> users = new HashSet<>();

    @ElementCollection(fetch = FetchType.EAGER)
    Set<MessagingUser> invited = new HashSet<>();

    @OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    private Set<Channel> subChannels = new HashSet<>();

    public boolean invite(Set<MessagingUser> toInvite) {
        // Don't invite users that are already in channel
        toInvite.removeAll(users);
        return invited.addAll(toInvite);
    }

    public boolean unInvite(Set<MessagingUser> toUnInvite) {
        return invited.removeAll(toUnInvite);
    }

    public boolean join(MessagingUser toJoin) {
        if (invited.contains(toJoin)) {
            invited.remove(toJoin);
            return users.add(toJoin);
        } else if (isPublic) {
            return users.add(toJoin);
        } else if (isEditor()) {
            return users.add(toJoin);
        } else {
            return false;
        }
    }

    public boolean isModerator(MessagingUser user) {
        return moderators.contains(user);
    }

    public boolean isMember(MessagingUser user){return users.contains(user);}

    public boolean add(Channel subChannel) {
        return subChannels.add(subChannel);
    }

    public boolean addModerators(Set<MessagingUser> moderatorUsers) {
        moderatorUsers.retainAll(this.users);
        return moderators.addAll(moderatorUsers);
    }

    public boolean removeModerators(Set<MessagingUser> moderatorUsers) {
        Set<MessagingUser> currentModerators = new HashSet<>(moderators);
        currentModerators.removeAll(moderatorUsers);

        if (currentModerators.isEmpty()) {
            return false;
        } else {
            moderators = currentModerators;
            return true;
        }
    }

    public boolean addUsers(Set<MessagingUser> channelUsers) {
        channelUsers.retainAll(this.users);
        return moderators.addAll(channelUsers);
    }

    public boolean removeUsers(Set<MessagingUser> usersToRemove) {
        Set<MessagingUser> currentUsers = new HashSet<>(users);
        Set<MessagingUser> currentModerators = new HashSet<>(moderators);
        currentModerators.removeAll(usersToRemove);

        if (currentModerators.isEmpty()) {
            return false;
        }
        boolean removed = currentUsers.removeAll(usersToRemove);

        if (removed) {
            this.users = currentUsers;
            this.moderators = currentModerators;
        }
        return removed;
    }

    public boolean addUser(MessagingUser channelUser) {
        return users.add(channelUser);
    }

    public boolean addModerator(MessagingUser channelModerator) {
        return moderators.add(channelModerator);
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Channel channel = (Channel) o;

        return id == channel.id;
    }


}
