package selabws19.team2.graphqlskeleton.application.model;

import selabws19.team2.graphqlskeleton.domain.user.data.model.UserDomain;
import selabws19.team2.graphqlskeleton.infrastructure.model.User;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ChannelDTO {
    public int id;
    public String name;
    public UserDTO creator;
    public boolean isPublic;
    public Set<UserDTO> moderators = new HashSet<>();
    public Set<UserDTO> users = new HashSet<>();
    public Set<UserDTO> invited = new HashSet<>();
    public Set<SubChannelDTO> subChannels = new HashSet<>();
    public List<MessageDTO> messages;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public UserDTO getCreator() {
        return creator;
    }

    public void setCreator(UserDTO creator) {
        this.creator = creator;
    }

    public boolean isPublic() {
        return isPublic;
    }

    public void setPublic(boolean aPublic) {
        isPublic = aPublic;
    }

    public Set<UserDTO> getModerators() {
        return moderators;
    }

    public void setModerators(Set<UserDTO> moderators) {
        this.moderators = moderators;
    }

    public Set<UserDTO> getUsers() {
        return users;
    }

    public void setUsers(Set<UserDTO> users) {
        this.users = users;
    }

    public Set<UserDTO> getInvited() {
        return invited;
    }

    public void setInvited(Set<UserDTO> invited) {
        this.invited = invited;
    }

    public Set<SubChannelDTO> getSubChannels() {
        return subChannels;
    }

    public void setSubChannels(Set<SubChannelDTO> subChannels) {
        this.subChannels = subChannels;
    }

    public List<MessageDTO> getMessages() {
        return messages;
    }

    public void setMessages(List<MessageDTO> messages) {
        this.messages = messages;
    }
}
