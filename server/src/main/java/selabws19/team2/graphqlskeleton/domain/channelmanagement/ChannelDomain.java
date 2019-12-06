package selabws19.team2.graphqlskeleton.domain.channelmanagement;


import selabws19.team2.graphqlskeleton.infrastructure.model.SubChannel;

import java.util.HashSet;
import java.util.Set;


class ChannelDomain {
    String name;
    int id;
    ChannelUser creator;
    boolean isPublic;
    Set<ChannelUser> moderators = new HashSet<>();
    Set<ChannelUser> users = new HashSet<>();
    Set<ChannelUser> invited = new HashSet<>();

    Set<SubChannelDomain> subChannels = new HashSet<>();


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        ChannelDomain that = (ChannelDomain) o;

        return id == that.id;
    }

    @Override
    public int hashCode() {
        return id;
    }
}
