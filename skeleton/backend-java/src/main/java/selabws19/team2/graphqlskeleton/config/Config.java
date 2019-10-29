package selabws19.team2.graphqlskeleton.config;

/**
 * Configuration file for the project
 * @author Christopher Kelter
 */
public class Config {
    public static final long JWT_TOKEN_VALIDITY = 60;    // in seconds
    public static final String JWT_TOKEN_SECRET = "TEST";
    public static final int REFRESH_TOKEN_VALIDITY = 30;   //in days
    public static final int REFRESH_TOKEN_LENGTH = 10;
}
