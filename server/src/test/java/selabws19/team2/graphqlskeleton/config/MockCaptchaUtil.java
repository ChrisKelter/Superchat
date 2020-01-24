package selabws19.team2.graphqlskeleton.config;

import org.mockito.Mockito;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import selabws19.team2.graphqlskeleton.domain.authentication.CaptchaUtil;

/**
 * The @Profile annotation tells Spring to apply this configuration only when the “test” profile is active.
 * The @Primary annotation is there to make sure this instance is used instead of a real one for autowiring.
 * <a href="https://www.baeldung.com/injecting-mocks-in-spring">Source</a>
 */
@Profile("test")
@Configuration
public class MockCaptchaUtil {
    @Bean
    @Primary
    public CaptchaUtil captchaUtil() {
        return Mockito.mock(CaptchaUtil.class);
    }
}
