package selabws19.team2.graphqlskeleton.domain.messaging;

import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.domain.ModelFactory;
import selabws19.team2.graphqlskeleton.domain.user.UserDTO;
import selabws19.team2.graphqlskeleton.domain.user.UserService;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
class Factory extends ModelFactory {

    private final UserService userService;

    public Factory(UserService userService) {
        this.userService = userService;
    }

    ChannelDomain toDomain(Channel channel) {
        return create(channel, ChannelDomain.class);
    }

    ChannelDTO toDTO(ChannelDomain channel) {
        ChannelDTO dto = create(channel, ChannelDTO.class);
        dto.setIsPublic(channel.getIsPublic());

        dto.setCreator(userService.load(dto.getCreator().username));
        dto.setInvited(dto.getInvited().stream().map(userDTO ->
                userService.load(userDTO.username)).collect(Collectors.toSet()));
        dto.setUsers(dto.getUsers().stream().map(userDTO ->
                userService.load(userDTO.username)).collect(Collectors.toSet()));
        dto.setModerators(dto.getModerators().stream().map(userDTO ->
                userService.load(userDTO.username)).collect(Collectors.toSet()));
        dto.setSubChannels(dto.getSubChannels().stream().peek(subChannelDTO ->
                subChannelDTO.setCreator(
                        userService.load(subChannelDTO.getCreator().username)))
                .collect(Collectors.toSet()));
        return dto;
    }

    Channel toJPA(ChannelDomain channel) {
        return create(channel, Channel.class);
    }

    public MessagingUser toDomain(UserDTO user) {
        return create(user, MessagingUser.class);
    }

    public Set<ChannelDTO> toDTOSet(Set<ChannelDomain> channelDomainSet) {
        return channelDomainSet.stream().map(this::toDTO).collect(Collectors.toSet());
    }

    public List<ChannelDTO> toDTOList(List<ChannelDomain> channelDomainSet) {
        return channelDomainSet.stream().map(this::toDTO).collect(Collectors.toList());
    }

    public Set<ChannelDomain> toChannelDomainSet(Set<Channel> channelSet) {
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

    public ChannelDomain toDomain(ChannelDTO channelDTO) {
        ChannelDomain channelDomain = create(channelDTO, ChannelDomain.class);
        return channelDomain;
    }
}
