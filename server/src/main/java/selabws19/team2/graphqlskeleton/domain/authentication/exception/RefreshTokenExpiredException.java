package selabws19.team2.graphqlskeleton.domain.authentication.exception;

public class RefreshTokenExpiredException extends Exception {
    public RefreshTokenExpiredException(String msg) {
        super(msg);
    }
}
