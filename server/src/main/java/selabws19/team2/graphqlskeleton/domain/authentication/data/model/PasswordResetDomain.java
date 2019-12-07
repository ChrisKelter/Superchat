package selabws19.team2.graphqlskeleton.domain.authentication.data.model;

import java.util.Date;

public class PasswordResetDomain {
    private AuthUser user;
    private String resetToken;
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
