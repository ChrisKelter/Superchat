package selabws19.team2.graphqlskeleton.domain.authentication;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
public class PasswordReset implements Serializable {


    @GeneratedValue
    @Id
    Long id;


    @OneToOne(cascade = CascadeType.REMOVE)
//    @Id
    private AuthUser user;

    private String resetToken;
    @Temporal(TemporalType.TIMESTAMP)
    private Date expireDate;

    public AuthUser getUser() {
        return user;
    }

    public void setUser(AuthUser user) {
        this.user = user;
    }

    public String getResetToken() {
        return resetToken;
    }

    public void setResetToken(String resetToken) {
        this.resetToken = resetToken;
    }

    public Date getExpireDate() {
        return expireDate;
    }

    public void setExpireDate(Date expireDate) {
        this.expireDate = expireDate;
    }
}
