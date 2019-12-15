package selabws19.team2.graphqlskeleton.domain2.authentication.exception;

public class RefreshTokenNonExistenceException extends Exception {
    public RefreshTokenNonExistenceException(String msg) {
        super(msg);
    }
}
