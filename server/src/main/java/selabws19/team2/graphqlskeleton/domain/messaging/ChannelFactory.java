package selabws19.team2.graphqlskeleton.domain.messaging;

import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.domain.ModelFactory;
import selabws19.team2.graphqlskeleton.domain.messaging.DTO.ChannelDTO;
import selabws19.team2.graphqlskeleton.domain.user.UserDTO;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

@Component
class ChannelFactory extends ModelFactory {

    private final UserFactory userFactory;

    private final SubChannelFactory subChannelFactory;

    final MessageFactory messageFactory;

    public ChannelFactory(UserFactory userFactory, SubChannelFactory subChannelFactory, MessageFactory messageFactory) {
        this.userFactory = userFactory;
        this.subChannelFactory = subChannelFactory;
        this.messageFactory = messageFactory;
    }


    ChannelDTO toDTO(Channel channel) {
        ChannelDTO dto = create(channel, ChannelDTO.class);
        dto = new ChannelDTO();


        dto.setId(channel.getId());
        dto.setName(channel.getName());
        dto.setIsPublic(channel.getIsPublic());

        dto.setMessages(messageFactory.createDTOList(channel.getMessages()));

        dto.setCreator(userFactory.createDTO(channel.getCreator()));

        dto.setInvited(userFactory.createDTOSet(channel.getInvited()));
        dto.setUsers(userFactory.createDTOSet(channel.getUsers()));
        dto.setModerators(userFactory.createDTOSet(channel.getModerators()));

        dto.setSubChannels(subChannelFactory.createDTOSet(channel.getSubChannels()));

        return dto;
    }


    public Set<ChannelDTO> toDTOSet(Collection<Channel> channelDomainSet) {
        return channelDomainSet.stream().map(this::toDTO).collect(Collectors.toSet());
    }

    public Set<MessagingUser> toUserDomainSet(Set<UserDTO> userDTOList) {
        return createSet(userDTOList, MessagingUser.class);
    }

    public Channel toDomain(ChannelDTO channelDTO) {
        return create(channelDTO, Channel.class);
    }
}
