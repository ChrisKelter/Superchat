package selabws19.team2.graphqlskeleton.domain.authentication.data.factory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.domain.authentication.data.model.RefreshTokenDomain;
import selabws19.team2.graphqlskeleton.infrastructure.model.RefreshToken;

import javax.annotation.PostConstruct;

@Component
public class RefreshTokenFactory {
    private ObjectMapper mapper = new ObjectMapper();

    @PostConstruct
    private void init() {
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public RefreshTokenDomain create(RefreshToken refreshToken) {
        try {
            String json = mapper.writeValueAsString(refreshToken);
            return mapper.readValue(json, RefreshTokenDomain.class);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
        return new RefreshTokenDomain();
    }

    public RefreshToken create(RefreshTokenDomain refreshToken) {
        try {
            String json = mapper.writeValueAsString(refreshToken);
            return mapper.readValue(json, RefreshToken.class);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
        return new RefreshToken();
    }
}
