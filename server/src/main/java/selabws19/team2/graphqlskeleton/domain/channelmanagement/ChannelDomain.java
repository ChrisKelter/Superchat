package selabws19.team2.graphqlskeleton.domain.channelmanagement;


import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@EqualsAndHashCode(of = "id")
class ChannelDomain {
    private String name;
    private int id;
    private ChannelUser creator;
    private boolean isPublic;
    private Set<ChannelUser> moderators = new HashSet<>();
    private Set<ChannelUser> users = new HashSet<>();
    private Set<ChannelUser> invited = new HashSet<>();
    private Set<SubChannelDomain> subChannels = new HashSet<>();

    public boolean invite(Set<ChannelUser> toInvite) {
        // Don't invite users that are alredy in channel
        toInvite.removeAll(users);
        return invited.addAll(toInvite);
    }

    public boolean join(ChannelUser toJoin) {
        if (invited.contains(toJoin)) {
            invited.remove(toJoin);
            return users.add(toJoin);
        } else if (isPublic || toJoin.isEditor()) {
            return users.add(toJoin);
        } else {
            return false;
        }
    }

    public boolean isModerator(ChannelUser user) {
        return moderators.contains(user);
    }

    public boolean add(SubChannelDomain subChannel) {
        return subChannels.add(subChannel);
    }

    public boolean addModerator(ChannelUser moderator) {
        return moderators.add(moderator);
    }

    public boolean addUser(ChannelUser creator) {
        return users.add(creator);
    }
}
