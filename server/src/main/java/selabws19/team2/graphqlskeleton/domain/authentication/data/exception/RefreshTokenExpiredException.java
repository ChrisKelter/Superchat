package selabws19.team2.graphqlskeleton.domain.authentication.data.exception;

public class RefreshTokenExpiredException extends Exception {
    public RefreshTokenExpiredException(String msg) {
        super(msg);
    }
}
