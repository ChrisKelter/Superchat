package selabws19.team2.graphqlskeleton.domain.messaging;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.EqualsAndHashCode;

import javax.persistence.Embeddable;

/**
 * Represents a User in the MessagingDomain
 *
 * @author Oskar Neuhuber
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
@Embeddable
class MessagingUser {
    private String username;
}
// TODO:maybe rename to justz User, because it's only acessible inside the domain anyway
