package selabws19.team2.graphqlskeleton.domain.channelmanagement;

import com.coxautodev.graphql.tools.GraphQLMutationResolver;
import com.coxautodev.graphql.tools.GraphQLQueryResolver;
import com.coxautodev.graphql.tools.GraphQLSubscriptionResolver;
import org.reactivestreams.Publisher;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

/**
 * ChannelResolver bridges between domain and graphql ( application)
 *
 * @author Oskar Neuhuber
 */
@Component
public class ChannelResolver implements GraphQLQueryResolver, GraphQLMutationResolver, GraphQLSubscriptionResolver {
    private final ChannelService channelService;

    public ChannelResolver(ChannelService channelService) {
        this.channelService = channelService;
    }

    public List<ChannelDomain> allChannels() {
        return channelService.getAll();
    }

    @PreAuthorize("hasAuthority('CHANNEL_EDITOR')")
    public ChannelDomain createChannel(ChannelDomain channel) {
        return channelService.create(channel);
    }

    public ChannelDomain channelById(Integer id) {
        return channelService.load(id);
    }

    public ChannelDomain updateChannel(ChannelDomain channel) {
        return channelService.update(channel);
    }

    public boolean deleteChannel(int id) {
        return channelService.delete(id);
    }

    public boolean inviteUsers(int channelId, List<String> usernames) {
        return channelService.invite(channelId, usernames);
    }

    public Publisher<Set<ChannelDomain>> invitations() {
        return channelService.invitationSubscription();
    }

    public ChannelDomain joinChannel(int channelId) {
        return channelService.join(channelId);
    }
}
