package selabws19.team2.graphqlskeleton.domain.channelmanagement;


import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@EqualsAndHashCode(of = "id")
public class SubChannelDomain {
    private String name;
    private int id;
    private ChannelUser creator;
}
