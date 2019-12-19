package selabws19.team2.graphqlskeleton.domain.authentication.exception;

public class RefreshTokenNonExistenceException extends Exception {
    public RefreshTokenNonExistenceException(String msg) {
        super(msg);
    }
}
