package selabws19.team2.graphqlskeleton.domain.messaging.DTO;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import selabws19.team2.graphqlskeleton.domain.user.UserDTO;

import java.util.List;

@Getter
@Setter
@EqualsAndHashCode(of = "id")
public class SubChannelDTO {
    private int id;
    private String name;
    private UserDTO creator;
    private List<MessageDTO> messages;
}
