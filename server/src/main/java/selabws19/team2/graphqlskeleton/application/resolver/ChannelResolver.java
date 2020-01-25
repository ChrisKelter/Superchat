package selabws19.team2.graphqlskeleton.application.resolver;

import com.coxautodev.graphql.tools.GraphQLMutationResolver;
import com.coxautodev.graphql.tools.GraphQLQueryResolver;
import com.coxautodev.graphql.tools.GraphQLSubscriptionResolver;
import org.reactivestreams.Publisher;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.domain.messaging.ChannelService;
import selabws19.team2.graphqlskeleton.domain.messaging.DTO.ChannelDTO;
import selabws19.team2.graphqlskeleton.domain.user.UserDTO;

import java.util.Set;

/**
 * ChannelResolver bridges between domain and graphql (application)
 *
 * @author Oskar Neuhuber
 */
@Component
public class ChannelResolver implements GraphQLQueryResolver, GraphQLMutationResolver, GraphQLSubscriptionResolver {
    private final ChannelService channelService;

    public ChannelResolver(ChannelService channelService) {
        this.channelService = channelService;
    }

    public Set<ChannelDTO> allChannels() {
        return channelService.getAll();
    }

    @PreAuthorize("hasAuthority('CHANNEL_EDITOR')")
    public ChannelDTO createChannel(ChannelDTO channel) {
        return channelService.create(channel);
    }

    public ChannelDTO channelById(Integer id) {
        return channelService.load(id);
    }

    public ChannelDTO updateChannel(ChannelDTO channel) {
        return channelService.update(channel);
    }

    public boolean deleteChannel(int id) {
        return channelService.delete(id);
    }

    public boolean inviteUsers(int channelId, Set<UserDTO> usernames) {
        return channelService.invite(channelId, usernames);
    }

    public boolean unInviteUsers(int channelId, Set<UserDTO> usernames) {
        return channelService.unInvite(channelId, usernames);
    }

    public boolean removeInvitation(int channelId) {
        return channelService.removeInvitation(channelId);
    }

    public boolean addModerators(int channelId, Set<UserDTO> usernames) {
        return channelService.addModerators(channelId, usernames);
    }

    public boolean removeModerators(int channelId, Set<UserDTO> usernames) {
        return channelService.removeModerators(channelId, usernames);
    }

    public boolean removeUsers(int channelId, Set<UserDTO> usernames) {
        return channelService.removeUsers(channelId, usernames);
    }

    public Set<ChannelDTO> invitations(){
        return channelService.invitations();
    }

    public Publisher<Set<ChannelDTO>> invitationSubscription() {
        try {
            return channelService.invitationSubscription();
        }catch (AuthenticationException e){
            return null;
        }
    }

    public Publisher<Boolean> channelSubscription() {
        try {
            return channelService.channelSubscription();
        }catch (AuthenticationException e){
            return null;
        }
    }



    public ChannelDTO joinChannel(int channelId) {
        return channelService.join(channelId);
    }

    public ChannelDTO addSubChannel(int channelId, String name){
        return channelService.addSubChannel(channelId, name);
    }
}
