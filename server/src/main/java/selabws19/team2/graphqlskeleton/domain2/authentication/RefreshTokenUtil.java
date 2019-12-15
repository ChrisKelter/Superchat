package selabws19.team2.graphqlskeleton.domain2.authentication;

import org.apache.commons.codec.binary.Base64;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import selabws19.team2.graphqlskeleton.domain2.authentication.AuthUser;
import selabws19.team2.graphqlskeleton.domain2.authentication.RefreshTokenRepository;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Random;

/**
 * Service for accessing and manipulation {@link RefreshToken}
 * @author Christopher Kelter
 */
@Service
public class RefreshTokenUtil implements Serializable {
    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${jwt.refreshtoken.validity}")
    private int refreshTokenValidity;

    @Value("${jwt.refreshtoken.length}")
    private int refreshTokenLength;

    private final Logger logger = LoggerFactory.getLogger(RefreshTokenUtil.class);

    public RefreshTokenUtil(RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
    }

    /**
     * Generates and saves {@link RefreshToken} for username
     * @param user to generate {@link RefreshToken} for
     * @return {@link RefreshToken}
     */
    public RefreshToken generateRefreshToken(AuthUser user) {
        RefreshToken refreshToken = exists(user) ? load(user) : new RefreshToken();
        Date expireDate = getExpireDate();
        refreshToken.setUser(user);
        refreshToken.setExpireDate(expireDate);
        refreshToken.setToken(generateToken(user, expireDate));

        return save(refreshToken);
    }

    /**
     * Loads {@link RefreshToken} with specific username
     * @param user of {@link RefreshToken}
     * @return {@link RefreshToken}
     */
    public RefreshToken load(AuthUser user) {
        return refreshTokenRepository.findFirstByUser(user);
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
    public boolean exists(AuthUser user) {
        return refreshTokenRepository.existsRefreshTokenByUser(user);
    }

    /**
     * Checks if {@link RefreshToken} exists with specific token. Return true if exists
     * @param token to check if exists
     * @return boolean
     */
    public boolean exists(String token) {
        return refreshTokenRepository.existsRefreshTokenByToken(token);
    }

    /**
     * Saves new {@link RefreshToken} and deletes old {@link RefreshToken} if for {@link RefreshToken#user}
     * a {@link RefreshToken} exists
     * @param refreshToken to save
     * @return {@link RefreshToken}
     */
    public RefreshToken save(RefreshToken refreshToken) {
        return refreshTokenRepository.save(refreshToken);
    }

    /**
     * Deletes given {@link RefreshToken}
     * @param refreshToken to delete
     */
    public void delete(RefreshToken refreshToken) {
        refreshTokenRepository.delete(refreshToken);
        logger.info("Refresh token deleted");
    }

    /**
     * Deletes {@link RefreshToken} by user if {@link RefreshToken} for user exists
     * @param user of {@link RefreshToken} to delete
     */
    public void delete(AuthUser user) {
        if (exists(user)) {
            delete(load(user));
        }
    }

    /**
     * Generates random String
     * @return String
     */
    private String getRandomString() {
        byte[] array = new byte[refreshTokenLength];
        new Random().nextBytes(array);
        return new String(array, StandardCharsets.UTF_8);
    }

    /**
     * Generates a base64 encoded refresh token with username, expire date and random string
     * @param user to add to token
     * @param expireDate to add to token
     * @return String
     */
    private String generateToken(AuthUser user, Date expireDate) {
        String decodedData = user.getUsername() + getRandomString() + expireDate.getTime();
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
