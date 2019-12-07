package selabws19.team2.graphqlskeleton.domain.channelmanagement;


import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
class ChannelDomain {
    private String name;
    private int id;
    private ChannelUser creator;
    private boolean isPublic;
    private Set<ChannelUser> moderators = new HashSet<>();
    private Set<ChannelUser> users = new HashSet<>();
    private Set<ChannelUser> invited = new HashSet<>();
    private Set<SubChannelDomain> subChannels = new HashSet<>();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        ChannelDomain that = (ChannelDomain) o;

        return getId() == that.getId();
    }

    @Override
    public int hashCode() {
        return getId();
    }

}
