package selabws19.team2.graphqlskeleton.domain2.authentication;

import javax.persistence.*;
import java.util.Date;

/**
 * Entity representing RefreshTokens
 * @author Christopher Kelter
 */
@Entity
public class RefreshToken {
    @GeneratedValue
    @Id
    private int id;

    @OneToOne(cascade = CascadeType.REMOVE)
    private AuthUser user;
    private String token;
    @Temporal(TemporalType.TIMESTAMP)
    private Date expireDate;

    public int getId() {
        return id;
    }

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
