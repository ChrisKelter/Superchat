package selabws19.team2.graphqlskeleton.application.model;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import selabws19.team2.graphqlskeleton.infrastructure.model.User;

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
