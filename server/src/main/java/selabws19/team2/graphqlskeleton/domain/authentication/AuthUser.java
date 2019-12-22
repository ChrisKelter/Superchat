package selabws19.team2.graphqlskeleton.domain.authentication;

import javax.persistence.Entity;
import javax.persistence.Id;

/**
 * Entity for representing AuthUser
 */
@Entity
public class AuthUser {
    @Id
    private String username;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
