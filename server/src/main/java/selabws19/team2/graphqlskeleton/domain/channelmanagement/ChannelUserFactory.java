package selabws19.team2.graphqlskeleton.domain.channelmanagement;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.infrastructure.model.User;

import javax.annotation.PostConstruct;

@Component
public
class ChannelUserFactory {
    private ObjectMapper mapper = new ObjectMapper();

    @PostConstruct
    private void init() {
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public ChannelUser createUser(User user) {
        try {
            String json = mapper.writeValueAsString(user);
            return mapper.readValue(json, ChannelUser.class);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
        return new ChannelUser();
    }

    public User createUser(ChannelUser user) {
        try {
            String json = mapper.writeValueAsString(user);
            return mapper.readValue(json, User.class);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
        return new User();
    }
}
