package selabws19.team2.graphqlskeleton.data.refreshtoken;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import java.util.Date;

/**
 * Entity representing RefreshTokens
 * @author Christopher Kelter
 */
@Entity
public class RefreshToken {
    @Id
    private String token;
    private String username;
    @Temporal(TemporalType.TIMESTAMP)
    private Date expireDate;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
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
