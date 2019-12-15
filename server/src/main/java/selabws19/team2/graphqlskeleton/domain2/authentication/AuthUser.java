package selabws19.team2.graphqlskeleton.domain2.authentication;

import javax.persistence.Entity;
import javax.persistence.Id;

@Entity
class AuthUser {
    @Id
    private String username;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
