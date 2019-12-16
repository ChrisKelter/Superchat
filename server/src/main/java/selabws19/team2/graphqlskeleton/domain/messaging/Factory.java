package selabws19.team2.graphqlskeleton.domain.messaging;

import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.domain.ModelFactory;
import selabws19.team2.graphqlskeleton.domain.user.UserDTO;

import java.util.List;
import java.util.Set;

@Component
class Factory extends ModelFactory{

    ChannelDomain toDomain(Channel channel) {
        return create(channel, ChannelDomain.class);
    }

    ChannelDTO toDTO(ChannelDomain channel) {
        return create(channel, ChannelDTO.class);
    }

    Channel toJPA(ChannelDomain channel) {
        return create(channel, Channel.class);
    }

    public MessagingUser toDomain(UserDTO user) {
        return create(user, MessagingUser.class);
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

    public Set<MessagingUser> toUserDomainSet(Set<UserDTO> userDTOList) {
        return createSet(userDTOList, MessagingUser.class);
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
