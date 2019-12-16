package selabws19.team2.graphqlskeleton.domain.messaging;


import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@EqualsAndHashCode(of = "id")
class SubChannelDomain {
    private String name;
    private int id;
    private MessagingUser creator;
}
