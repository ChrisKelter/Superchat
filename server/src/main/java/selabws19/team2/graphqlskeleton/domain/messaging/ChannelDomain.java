package selabws19.team2.graphqlskeleton.domain.messaging;


import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

import static selabws19.team2.graphqlskeleton.domain.messaging.AuthUtil.isEditor;

@Getter
@Setter
@EqualsAndHashCode(of = "id")
class ChannelDomain {
    private String name;
    private int id;
    private MessagingUser creator;
    private Boolean isPublic;
    private Set<MessagingUser> moderators = new HashSet<>();
    private Set<MessagingUser> users = new HashSet<>();
    private Set<MessagingUser> invited = new HashSet<>();
    private Set<SubChannelDomain> subChannels = new HashSet<>();

    public boolean invite(Set<MessagingUser> toInvite) {
        // Don't invite users that are alredy in channel
        toInvite.removeAll(users);
        return invited.addAll(toInvite);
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

    public boolean add(SubChannelDomain subChannel) {
        return subChannels.add(subChannel);
    }

    public boolean addModerator(MessagingUser moderator) {
        return moderators.add(moderator);
    }

    public boolean addUser(MessagingUser creator) {
        return users.add(creator);
    }
}
