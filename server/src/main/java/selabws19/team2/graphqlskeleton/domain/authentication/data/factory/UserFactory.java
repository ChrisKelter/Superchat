package selabws19.team2.graphqlskeleton.domain.authentication.data.factory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.domain.authentication.data.model.AuthUser;
import selabws19.team2.graphqlskeleton.infrastructure.model.User;

import javax.annotation.PostConstruct;

@Component
public class UserFactory {
    private ObjectMapper mapper = new ObjectMapper();

    @PostConstruct
    private void init() {
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public AuthUser createAuthUser(User user) {
        try {
            String json = mapper.writeValueAsString(user);
            return mapper.readValue(json, AuthUser.class);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
        return new AuthUser();
    }

    public User createUser(AuthUser user) {
        try {
            String json = mapper.writeValueAsString(user);
            return mapper.readValue(json, User.class);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
        return new User();
    }
}
