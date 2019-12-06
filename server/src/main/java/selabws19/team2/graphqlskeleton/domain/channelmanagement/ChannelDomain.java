package selabws19.team2.graphqlskeleton.domain.channelmanagement;


import java.util.HashSet;
import java.util.Set;


public class ChannelDomain {
    String name;
    int id;
    ChannelUser creator;
    boolean isPublic;
    Set<ChannelUser> moderators = new HashSet<>();
    Set<ChannelUser> users = new HashSet<>();
    Set<ChannelUser> invited = new HashSet<>();

    Set<SubChannelDomain> subChannels = new HashSet<>();

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public ChannelUser getCreator() {
        return creator;
    }

    public void setCreator(ChannelUser creator) {
        this.creator = creator;
    }

    public boolean isPublic() {
        return isPublic;
    }

    public void setPublic(boolean aPublic) {
        isPublic = aPublic;
    }

    public Set<ChannelUser> getModerators() {
        return moderators;
    }

    public void setModerators(Set<ChannelUser> moderators) {
        this.moderators = moderators;
    }

    public Set<ChannelUser> getUsers() {
        return users;
    }

    public void setUsers(Set<ChannelUser> users) {
        this.users = users;
    }

    public Set<ChannelUser> getInvited() {
        return invited;
    }

    public void setInvited(Set<ChannelUser> invited) {
        this.invited = invited;
    }

    public Set<SubChannelDomain> getSubChannels() {
        return subChannels;
    }

    public void setSubChannels(Set<SubChannelDomain> subChannels) {
        this.subChannels = subChannels;
    }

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
