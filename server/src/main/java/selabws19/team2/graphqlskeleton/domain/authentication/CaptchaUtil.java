package selabws19.team2.graphqlskeleton.domain.authentication;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

@Component
class CaptchaUtil {
    private final RestTemplate restTemplate;

    public CaptchaUtil(RestTemplateBuilder restTemplateBuilder) {
        this.restTemplate = restTemplateBuilder.build();
    }

    @Value("${google.recaptcha.secret.key}")
    private String recaptchaSecret;

    @Value("${google.recaptcha.url}")
    private String url;

    @Value("${google.recaptcha.min.score}")
    private double minScore;

    public boolean validateToken(String token) {
        Map<String, String> data = new TreeMap<>();
        data.put("secret", recaptchaSecret);
        data.put("response", token);

        CaptchaResponse response = restTemplate.postForObject(url, generateFormData(data), CaptchaResponse.class);
        if(response != null && response.isSuccess()) {
            return response.getScore() > minScore;
        }

        else {
            return false;
        }
    }

    private static HttpEntity<MultiValueMap<String, String>> generateFormData(Map<String, String> keyValue) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> data= new LinkedMultiValueMap<>();
        keyValue.forEach((k,v) -> {
            data.put(k, Collections.singletonList(v));
        });
        return new HttpEntity<>(data, headers);
    }
}
