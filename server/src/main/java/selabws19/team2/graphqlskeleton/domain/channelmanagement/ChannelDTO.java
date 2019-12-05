package selabws19.team2.graphqlskeleton.domain.channelmanagement;

import java.util.HashSet;
import java.util.Set;

public class ChannelDTO {

    private String name;
    private int id;
    private ChannelUser creator;
    private boolean isPublic;
    private Set<ChannelUser> moderators = new HashSet<>();
    private Set<ChannelUser> users = new HashSet<>();
    ;
    private Set<ChannelUser> invited = new HashSet<>();
    ;
    private Set<SubChannelDTO> subChannels = new HashSet<>();
    ;

    public void setName(String name) {
        this.name = name;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setCreator(ChannelUser creator) {
        this.creator = creator;
    }

    public void setIsPublic(boolean aPublic) {
        isPublic = aPublic;
    }

    public void setModerators(Set<ChannelUser> moderators) {
        this.moderators = moderators;
    }

    public void setUsers(Set<ChannelUser> users) {
        this.users = users;
    }

    public void setInvited(Set<ChannelUser> invited) {
        this.invited = invited;
    }

    public String getName() {
        return name;
    }

    public int getId() {
        return id;
    }

    public ChannelUser getCreator() {
        return creator;
    }

    public boolean isPublic() {
        return isPublic;
    }

    public Set<ChannelUser> getModerators() {
        return moderators;
    }

    public Set<ChannelUser> getUsers() {
        return users;
    }

    public Set<ChannelUser> getInvited() {
        return invited;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        ChannelDTO that = (ChannelDTO) o;

        return id == that.id;
    }

    @Override
    public int hashCode() {
        return id;
    }

    public Set<SubChannelDTO> getSubChannels() {
        return subChannels;
    }

    public void setSubChannels(Set<SubChannelDTO> subChannels) {
        this.subChannels = subChannels;
    }
}
