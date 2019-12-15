package selabws19.team2.graphqlskeleton.domain2.authentication.exception;

public class RefreshTokenExpiredException extends Exception {
    public RefreshTokenExpiredException(String msg) {
        super(msg);
    }
}
