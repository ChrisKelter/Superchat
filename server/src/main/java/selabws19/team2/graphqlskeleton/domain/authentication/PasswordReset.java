package selabws19.team2.graphqlskeleton.domain.authentication;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * Entity for Representing Password Recovery Tokens
 * @author Christopher Kelter
 * @version 1.0
 */
@Entity
public class PasswordReset implements Serializable {
    @Id
    private String token;

    @OneToOne
    private AuthUser user;
    @Temporal(TemporalType.TIMESTAMP)
    private Date expireDate;

    public AuthUser getUser() {
        return user;
    }

    public void setUser(AuthUser user) {
        this.user = user;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Date getExpireDate() {
        return expireDate;
    }

    public void setExpireDate(Date expireDate) {
        this.expireDate = expireDate;
    }
}
