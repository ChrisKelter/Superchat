package selabws19.team2.graphqlskeleton.infrastructure.model;

import javax.persistence.*;
import java.util.Date;

@Entity
public class PasswordReset {
    @Id
    @OneToOne(cascade = CascadeType.REMOVE)
    private User user;
    private String resetToken;
    @Temporal(TemporalType.TIMESTAMP)
    private Date expireDate;

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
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
