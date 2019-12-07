package selabws19.team2.graphqlskeleton.domain.channelmanagement;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.application.model.ChannelDTO;
import selabws19.team2.graphqlskeleton.application.model.UserDTO;
import selabws19.team2.graphqlskeleton.domain.ModelFactory;
import selabws19.team2.graphqlskeleton.infrastructure.model.Channel;
import selabws19.team2.graphqlskeleton.infrastructure.model.SubChannel;
import selabws19.team2.graphqlskeleton.infrastructure.model.User;

import javax.annotation.PostConstruct;
import java.util.List;
import java.util.Set;

@Component
class Factory extends ModelFactory{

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

    public Set<ChannelDomain> toChannelDomainSet(Set<Channel> channelSet){
        return createSet(channelSet, ChannelDomain.class);
    }

    public Set<ChannelUser> toUserDomainSet(Set<UserDTO> userDTOList) {
        return createSet(userDTOList, ChannelUser.class);
    }

    public List<ChannelDomain> toChannelDomainList(List<Channel> channelList) {
        return createList(channelList, ChannelDomain.class);
    }

    public SubChannel toJPA(SubChannelDomain subChannel) {
        return create(subChannel, SubChannel.class);
    }

    public SubChannelDomain toDomain(SubChannel subChannel) {
        return create(subChannel, SubChannelDomain.class);
    }
}
