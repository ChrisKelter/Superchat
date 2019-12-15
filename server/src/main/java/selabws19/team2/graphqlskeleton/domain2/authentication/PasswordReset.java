package selabws19.team2.graphqlskeleton.domain2.authentication;

import javax.persistence.*;
import java.util.Date;

@Entity
public class PasswordReset {
    @Id
    @OneToOne(cascade = CascadeType.REMOVE)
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
