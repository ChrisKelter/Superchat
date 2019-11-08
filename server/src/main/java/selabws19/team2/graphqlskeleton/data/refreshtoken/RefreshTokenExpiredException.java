package selabws19.team2.graphqlskeleton.data.refreshtoken;

public class RefreshTokenExpiredException extends Exception {
    public RefreshTokenExpiredException(String msg) {
        super(msg);
    }
}
