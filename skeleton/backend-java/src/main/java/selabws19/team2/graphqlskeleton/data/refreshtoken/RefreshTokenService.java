package selabws19.team2.graphqlskeleton.data.refreshtoken;


import org.apache.commons.codec.binary.Base64;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.Charset;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Random;

/**
 * Service for accessing and manipulation {@link RefreshToken}
 * @author Christopher Kelter
 */
@Service
public class RefreshTokenService {
    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Value("${jwt.refreshtoken.validity}")
    private int refreshTokenValidity;

    @Value("${jwt.refreshtoken.length}")
    private int refreshTokenLength;

    /**
     * Generates and saves a new {@link RefreshToken} for username
     * @param username to generate {@link RefreshToken} for
     * @return {@link RefreshToken}
     */
    public RefreshToken generateRefreshToken(String username) {
        Date expireDate = getExpireDate();

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUsername(username);
        refreshToken.setExpireDate(expireDate);
        refreshToken.setToken(generateToken(username, expireDate));
        
        return save(refreshToken);
    }

    /**
     * Loads {@link RefreshToken} with specific username
     * @param username of {@link RefreshToken}
     * @return {@link RefreshToken}
     */
    public RefreshToken loadByUsername(String username) {
        return refreshTokenRepository.findFirstByUsername(username);
    }

    /**
     * Loads {@link RefreshToken} with specific token
     * @param token of {@link RefreshToken}
     * @return {@link RefreshToken}
     */
    public RefreshToken load(String token) {
        return refreshTokenRepository.findFirstByToken(token);
    }

    /**
     * Checks if {@link RefreshToken} is expired. Returns true if expired
     * @param refreshToken to check
     * @return boolean
     */
    public boolean isTokenExpired(RefreshToken refreshToken) {
        return refreshToken.getExpireDate().before(new Date());
    }

    /**
     * Checks if {@link RefreshToken} exists with username. Return true if exists
     * @param user username of {@link RefreshToken}
     * @return boolean
     */
    public boolean refreshTokenExitsByUsername(String user) {
        return refreshTokenRepository.existsRefreshTokenByUsername(user);
    }

    /**
     * Checks if {@link RefreshToken} exists with specific token. Return true if exists
     * @param token to check if exists
     * @return boolean
     */
    public boolean refreshTokenExits(String token) {
        return refreshTokenRepository.existsRefreshTokenByToken(token);
    }

    /**
     * Saves new {@link RefreshToken} and deletes old {@link RefreshToken} if for {@link RefreshToken#username}
     * a {@link RefreshToken} exists
     * @param refreshToken to save
     * @return {@link RefreshToken}
     */
    public RefreshToken save(RefreshToken refreshToken) {
        delete(refreshToken.getUsername());
        return refreshTokenRepository.save(refreshToken);
    }

    /**
     * Deletes given {@link RefreshToken}
     * @param refreshToken to delete
     */
    public void delete(RefreshToken refreshToken) {
        refreshTokenRepository.delete(refreshToken);
    }

    /**
     * Deletes {@link RefreshToken} by username if {@link RefreshToken} for username exists
     * @param username of {@link RefreshToken} to delete
     */
    public void delete(String username) {
        if (refreshTokenExitsByUsername(username)) {
            refreshTokenRepository.delete(loadByUsername(username));
        }
    }

    /**
     * Generates random String
     * @return String
     */
    private String getRandomString() {
        byte[] array = new byte[refreshTokenLength];
        new Random().nextBytes(array);
        return new String(array, Charset.forName("UTF-8"));
    }

    /**
     * Generates a base64 encoded refresh token with username, expire date and random string
     * @param username to add to token
     * @param expireDate to add to token
     * @return String
     */
    private String generateToken(String username, Date expireDate) {
        String decodedData = username + getRandomString() + expireDate.getTime();
        Base64 base64 = new Base64();
        return new String(base64.encode(decodedData.getBytes()));
    }

    /**
     * Creates {@link Date} for new {@link RefreshToken} which
     * is ${jwt.refreshtoken.validity} days in the future
     * @return Date
     */
    private Date getExpireDate() {
        Calendar calendar = new GregorianCalendar();
        calendar.add(Calendar.DATE, refreshTokenValidity);
        return calendar.getTime();
    }
}
