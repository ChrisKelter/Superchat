package selabws19.team2.graphqlskeleton.domain.authentication;

import org.apache.commons.codec.binary.Base64;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Random;

/**
 * Util for accessing and manipulating {@link PasswordReset}
 * @author Christopher Kelter
 * @version 1.0
 */
@Component
class PasswordResetUtil {
    private final PasswordResetRepository passwordResetRepository;

    public PasswordResetUtil(PasswordResetRepository passwordResetRepository) {
        this.passwordResetRepository = passwordResetRepository;
    }

    @Value("${auth.resettoken.validity}")
    private int validityMinutes;

    @Value("${auth.resettoken.length}")
    private int resetTokenLength;

    /**
     * Retrieves a {@link PasswordReset} identified by its token
     * @param token of {@link PasswordReset}
     * @return {@link PasswordReset}
     */
    public PasswordReset load(String token) {
        return passwordResetRepository.findFirstByToken(token);
    }

    /**
     * Generates a new {@link PasswordReset} of the given user
     * @param authUser for which the {@link PasswordReset} will be created
     * @return generated and saved  {@link PasswordReset}
     */
    public PasswordReset generatePasswordReset(AuthUser authUser) {
        Date expireDate = getExpireDate();
        String token = generateToken(authUser, expireDate);

        PasswordReset passwordReset = new PasswordReset();
        passwordReset.setUser(authUser);
        passwordReset.setToken(token);
        passwordReset.setExpireDate(expireDate);

        return save(passwordReset);
    }

    /**
     * Saves {@link PasswordReset} permanently in the database
     * @param passwordReset to save
     * @return saved {@link PasswordReset}
     */
    public PasswordReset save(PasswordReset passwordReset) {
        return passwordResetRepository.save(passwordReset);
    }

    /**
     * Checks if an {@link RefreshToken} with given token exists and is not expired
     * @param token to check
     * @return true if {@link RefreshToken} exists and is not expired
     */
    public boolean exists(String token) {
        return passwordResetRepository.existsByTokenAndExpireDateBefore(token, new Date());
    }

    /**
     * checks if the {@link PasswordReset} has been expired
     * @param passwordReset to check
     * @return true if {@link PasswordReset} has been expired
     */
    public boolean expired(PasswordReset passwordReset) {
        return passwordResetRepository.existsByTokenAndExpireDateBefore(passwordReset.getToken(), new Date());
    }

    /**
     * Creates {@link Date} for new {@link PasswordReset} which
     * is ${jwt.refreshtoken.validity} minutes in the future
     * @return Date
     */
    private Date getExpireDate() {
        Calendar calendar = new GregorianCalendar();
        calendar.add(Calendar.MINUTE, validityMinutes);
        return calendar.getTime();
    }

    /**
     * Generates a base64 encoded reset token with username, expire date and random string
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
     * Generates random String
     * @return String
     */
    private String getRandomString() {
        byte[] array = new byte[resetTokenLength];
        new Random().nextBytes(array);
        return new String(array, StandardCharsets.UTF_8);
    }
}
