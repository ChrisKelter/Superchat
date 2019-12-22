package selabws19.team2.graphqlskeleton.domain.authentication;

import javax.persistence.*;
import java.util.Date;

/**
 * Entity representing RefreshTokens
 * @author Christopher Kelter
 * @version 1.1
 */
@Entity
class RefreshToken {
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
