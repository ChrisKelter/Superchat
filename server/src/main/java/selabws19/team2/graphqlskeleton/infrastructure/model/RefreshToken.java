package selabws19.team2.graphqlskeleton.infrastructure.model;

import selabws19.team2.graphqlskeleton.infrastructure.model.User;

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
    private User user;
    private String token;
    @Temporal(TemporalType.TIMESTAMP)
    private Date expireDate;

    public int getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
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
