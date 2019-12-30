package selabws19.team2.graphqlskeleton.domain.messaging.DTO;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import selabws19.team2.graphqlskeleton.domain.user.UserDTO;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@EqualsAndHashCode(of = "id")
public class MessageDTO {
    private int id;
    private UserDTO creator;
    private String text;
    private Date timestamp;
    private Set<TagDTO> tags=new HashSet<>();;
}
