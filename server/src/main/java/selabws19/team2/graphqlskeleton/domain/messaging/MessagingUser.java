package selabws19.team2.graphqlskeleton.domain.messaging;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.Entity;
import javax.persistence.Id;

@Getter
@Setter
@EqualsAndHashCode(of = "username")
@Entity
class MessagingUser {
    @Id
    private String username;
}
