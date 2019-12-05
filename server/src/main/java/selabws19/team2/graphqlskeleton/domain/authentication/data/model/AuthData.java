package selabws19.team2.graphqlskeleton.domain.authentication.data.model;

/**
 * This class is required for creating a response containing the JWT (=accessToken), the refreshToken to
 * renew the accessToken, the success attribute that says if authentication was successful and a message
 * attribute for sending messages
 * @author Christopher Kelter
 */
public class AuthData {
    private String message;
    private boolean success;
    private String accessToken;
    private String refreshToken;

    public AuthData() { }

    public AuthData(String accessToken, String refreshToken, boolean success) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.success = success;
    }


    public AuthData(String message, boolean success) {
        this.message = message;
        this.success = success;
        this.accessToken = null;
        this.refreshToken = null;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
}
