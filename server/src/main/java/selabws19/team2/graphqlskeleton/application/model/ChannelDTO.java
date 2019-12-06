package selabws19.team2.graphqlskeleton.application.model;

import selabws19.team2.graphqlskeleton.infrastructure.model.User;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ChannelDTO {
    public int id;
    public String name;
    public User creator;
    public boolean isPublic;
    public Set<UserDTO> moderators = new HashSet<>();
    public Set<UserDTO> users = new HashSet<>();
    public Set<UserDTO> invited = new HashSet<>();
    public Set<SubChannelDTO> subChannels = new HashSet<>();
    public List<MessageDTO> messages;
}
