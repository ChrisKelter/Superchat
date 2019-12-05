package selabws19.team2.graphqlskeleton.domain.authentication.data.exception;

public class RefreshTokenNonExistenceException extends Exception {
    public RefreshTokenNonExistenceException(String msg) {
        super(msg);
    }
}
