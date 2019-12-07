package selabws19.team2.graphqlskeleton.domain.authentication.util;

import org.apache.commons.codec.binary.Base64;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import selabws19.team2.graphqlskeleton.domain.authentication.data.model.AuthUser;
import selabws19.team2.graphqlskeleton.domain.authentication.data.model.PasswordResetDomain;
import selabws19.team2.graphqlskeleton.domain.authentication.data.model.RefreshTokenDomain;
import selabws19.team2.graphqlskeleton.domain.authentication.data.repository.PasswordResetRepository;

import java.nio.charset.StandardCharsets;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Random;

@Service
public class PasswordResetUtil {
    private final PasswordResetRepository passwordResetRepository;

    public PasswordResetUtil(PasswordResetRepository passwordResetRepository) {
        this.passwordResetRepository = passwordResetRepository;
    }

    @Value("${auth.resttoken.validity}")
    private int validityMinutes;

    @Value("${auth.resttoken.length}")
    private int resetTokenLength;

    public PasswordResetDomain generatePasswordReset(AuthUser authUser) {
        Date expireDate = getExpireDate();
        String token = generateToken(authUser, expireDate);

        PasswordResetDomain passwordResetDomain = new PasswordResetDomain();
        passwordResetDomain.setUser(authUser);
        passwordResetDomain.setResetToken(token);
        passwordResetDomain.setExpireDate(expireDate);

        return passwordResetRepository.save(passwordResetDomain);
    }

    /**
     * Creates {@link Date} for new {@link RefreshTokenDomain} which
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
