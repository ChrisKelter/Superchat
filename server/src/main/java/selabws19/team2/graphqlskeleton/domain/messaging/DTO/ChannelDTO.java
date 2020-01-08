package selabws19.team2.graphqlskeleton.domain.messaging.DTO;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import selabws19.team2.graphqlskeleton.domain.user.UserDTO;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@EqualsAndHashCode(of = "id")
public class ChannelDTO {
    private int id;
    private String name;
    private Boolean isBlocked;
    private UserDTO creator;
    private Boolean isPublic;
    private Set<UserDTO> moderators = new HashSet<>();
    private Set<UserDTO> users = new HashSet<>();
    private Set<UserDTO> invited = new HashSet<>();
    private Set<SubChannelDTO> subChannels = new HashSet<>();
    private Set<MessageDTO> messages = new HashSet<>();
}
