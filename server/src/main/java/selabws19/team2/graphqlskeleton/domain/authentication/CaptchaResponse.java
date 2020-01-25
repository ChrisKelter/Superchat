package selabws19.team2.graphqlskeleton.domain.authentication;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * {@link CaptchaResponse} is a POJO for the response data of
 * the Google Recaptcha Verify
 * @author Christopher Kelter
 * @version 1.0
 */
@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class CaptchaResponse {
    @JsonProperty("success")
    private boolean success;    // whether this request was a valid reCAPTCHA token for your site

    @JsonProperty("challenge_ts")
    private String challengeTs; // timestamp of the challenge load (ISO format yyyy-MM-dd'T'HH:mm:ssZZ)

    @JsonProperty("score")
    private double score;   // the score for this request (0.0 - 1.0)

    @JsonProperty("action")
    private String action;  // the action name for this request (important to verify)

    @JsonProperty("hostname")
    private String hostname;    // the hostname of the site where the reCAPTCHA was solved
}
