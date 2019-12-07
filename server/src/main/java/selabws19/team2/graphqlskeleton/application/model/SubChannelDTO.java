package selabws19.team2.graphqlskeleton.application.model;

import selabws19.team2.graphqlskeleton.domain2.user.User;

import java.util.List;

public class SubChannelDTO {
    public int id;
    public String name;
    public UserDTO creator;
    public List<MessageDTO> messages;
}
