package selabws19.team2.graphqlskeleton.domain.channelmanagement;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.infrastructure.model.Channel;

import javax.annotation.PostConstruct;

@Component
public class ChannelFactory {
    private ObjectMapper mapper = new ObjectMapper();

    @PostConstruct
    private void init() {
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public ManagedChannel createManagedChannel(Channel channel) {
        try {
            String json = mapper.writeValueAsString(channel);
            return mapper.readValue(json, ManagedChannel.class);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
        return new ManagedChannel();
    }

    public Channel createChannel(ManagedChannel channel) {
        try {
            String json = mapper.writeValueAsString(channel);
            return mapper.readValue(json, Channel.class);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
        return new Channel();
    }

}
