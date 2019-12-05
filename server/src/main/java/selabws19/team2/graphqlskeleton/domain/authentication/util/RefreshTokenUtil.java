package selabws19.team2.graphqlskeleton.domain.authentication.util;

import org.apache.commons.codec.binary.Base64;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import selabws19.team2.graphqlskeleton.domain.authentication.model.AuthUser;
import selabws19.team2.graphqlskeleton.domain.authentication.model.RefreshTokenDomain;
import selabws19.team2.graphqlskeleton.domain.authentication.repository.RefreshTokenRepository;
import selabws19.team2.graphqlskeleton.infrastructure.repository.RefreshTokenJpaRepository;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Random;

/**
 * Service for accessing and manipulation {@link RefreshTokenDomain}
 * @author Christopher Kelter
 */
@Service
public class RefreshTokenUtil implements Serializable {
    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Value("${jwt.refreshtoken.validity}")
    private int refreshTokenValidity;

    @Value("${jwt.refreshtoken.length}")
    private int refreshTokenLength;

    private final Logger logger = LoggerFactory.getLogger(RefreshTokenUtil.class);

    /**
     * Generates and saves {@link RefreshTokenDomain} for username
     * @param user to generate {@link RefreshTokenDomain} for
     * @return {@link RefreshTokenDomain}
     */
    public RefreshTokenDomain generateRefreshToken(AuthUser user) {
        RefreshTokenDomain refreshToken = refreshTokenExists(user) ? load(user) : new RefreshTokenDomain();
        Date expireDate = getExpireDate();
        refreshToken.setUser(user);
        refreshToken.setExpireDate(expireDate);
        refreshToken.setToken(generateToken(user, expireDate));

        return save(refreshToken);
    }

    /**
     * Loads {@link RefreshTokenDomain} with specific username
     * @param user of {@link RefreshTokenDomain}
     * @return {@link RefreshTokenDomain}
     */
    public RefreshTokenDomain load(AuthUser user) {
        return refreshTokenRepository.load(user);
    }

    /**
     * Loads {@link RefreshTokenDomain} with specific token
     * @param token of {@link RefreshTokenDomain}
     * @return {@link RefreshTokenDomain}
     */
    public RefreshTokenDomain load(String token) {
        return refreshTokenRepository.load(token);
    }

    /**
     * Checks if {@link RefreshTokenDomain} is expired. Returns true if expired
     * @param refreshToken to check
     * @return boolean
     */
    public boolean isTokenExpired(RefreshTokenDomain refreshToken) {
        return refreshToken.getExpireDate().before(new Date());
    }

    /**
     * Checks if {@link RefreshTokenDomain} exists with username. Return true if exists
     * @param user username of {@link RefreshTokenDomain}
     * @return boolean
     */
    public boolean refreshTokenExists(AuthUser user) {
        return refreshTokenRepository.refreshTokenExists(user);
    }

    /**
     * Checks if {@link RefreshTokenDomain} exists with specific token. Return true if exists
     * @param token to check if exists
     * @return boolean
     */
    public boolean refreshTokenExists(String token) {
        return refreshTokenRepository.refreshTokenExists(token);
    }

    /**
     * Saves new {@link RefreshTokenDomain} and deletes old {@link RefreshTokenDomain} if for {@link RefreshTokenDomain#user}
     * a {@link RefreshTokenDomain} exists
     * @param refreshToken to save
     * @return {@link RefreshTokenDomain}
     */
    public RefreshTokenDomain save(RefreshTokenDomain refreshToken) {
        return refreshTokenRepository.save(refreshToken);
    }

    /**
     * Deletes given {@link RefreshTokenDomain}
     * @param refreshToken to delete
     */
    public void delete(RefreshTokenDomain refreshToken) {
        refreshTokenRepository.delete(refreshToken);
        logger.info("Refresh token deleted");
    }

    /**
     * Deletes {@link RefreshTokenDomain} by user if {@link RefreshTokenDomain} for user exists
     * @param user of {@link RefreshTokenDomain} to delete
     */
    public void delete(AuthUser user) {
        if (refreshTokenExists(user)) {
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
     * Creates {@link Date} for new {@link RefreshTokenDomain} which
     * is ${jwt.refreshtoken.validity} days in the future
     * @return Date
     */
    private Date getExpireDate() {
        Calendar calendar = new GregorianCalendar();
        calendar.add(Calendar.DATE, refreshTokenValidity);
        return calendar.getTime();
    }
}
