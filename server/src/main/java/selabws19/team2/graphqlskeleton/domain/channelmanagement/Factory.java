package selabws19.team2.graphqlskeleton.domain.channelmanagement;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.application.model.ChannelDTO;
import selabws19.team2.graphqlskeleton.domain.ModelFactory;
import selabws19.team2.graphqlskeleton.infrastructure.model.Channel;
import selabws19.team2.graphqlskeleton.infrastructure.model.User;

import javax.annotation.PostConstruct;
import java.util.List;
import java.util.Set;

@Component
public class Factory extends ModelFactory{

    private ObjectMapper mapper = new ObjectMapper();

    @PostConstruct
    private void init() {
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    ChannelDomain toDomain(Channel channel) {
        return create(channel, ChannelDomain.class);
    }

    ChannelDTO toDTO(ChannelDomain channel) {
        return create(channel, ChannelDTO.class);
    }

    Channel toJPA(ChannelDomain channel) {
        return create(channel, Channel.class);
    }

    public ChannelUser toDomain(User user) {
        return create(user, ChannelUser.class);
    }

    public Set<ChannelDTO> toDTOSet(Set<ChannelDomain> channelDomainSet) {
        return createSet(channelDomainSet, ChannelDTO.class);
    }

    public List<ChannelDTO> toDTOList(List<ChannelDomain> channelDomainSet) {
        return createList(channelDomainSet,ChannelDTO.class);
    }

}
