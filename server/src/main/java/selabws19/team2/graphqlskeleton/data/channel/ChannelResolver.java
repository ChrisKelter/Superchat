package selabws19.team2.graphqlskeleton.data.channel;

import com.coxautodev.graphql.tools.GraphQLMutationResolver;
import com.coxautodev.graphql.tools.GraphQLQueryResolver;
import com.coxautodev.graphql.tools.GraphQLSubscriptionResolver;
import io.reactivex.Flowable;
import org.reactivestreams.Publisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.data.message.Message;
import selabws19.team2.graphqlskeleton.data.user.User;
import selabws19.team2.graphqlskeleton.data.user.UserService;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * ChannelResolver bridges between persistence and graphql for channel
 *
 * @author Oskar Neuhuber
 */
@Component
public class ChannelResolver implements GraphQLQueryResolver, GraphQLMutationResolver, GraphQLSubscriptionResolver {
    private final Logger logger = LoggerFactory.getLogger(ChannelResolver.class);
    private final ChannelService channelService;
    private final UserService userService;

    public ChannelResolver(
            ChannelService channelService,
            UserService userService
    )
    {
        this.channelService = channelService;
        this.userService = userService;
    }

    public Channel channelByName(String name) {
        return channelService.load(name);
    }

    public List<Channel> allChannels() {
        return new ArrayList<>(channelService.getAll());
    }

    @PreAuthorize("hasAuthority('CHANNEL_EDITOR')")
    public Channel createChannel(Channel channel) {
        User creator = userService.loadAuthenticated();

        if (!channelService.exists(channel.getId())) {
            Channel newChannel = new Channel();
            newChannel.rename(channel.getName());
            newChannel.setIsPublic(channel.getIsPublic());
            newChannel.setCreator(creator);
            newChannel.addModerator(creator);
            try {
                Channel savedChannel = channelService.save(newChannel);
                logger.info("New channel '{}' created by '{}'", channel.getName(), creator.getUsername());
                return savedChannel;
            } catch (AccessDeniedException e) {
                logger.info("'{}' tried to create channel '{}' with insufficient rights", creator.getUsername(), channel.getName());
                return null;
            }
        } else {
            logger.info("'{}' tried to create existing channel '{}'", creator.getUsername(), channel.getName());
            return null;    //name already exists
        }
    }

    public Channel channelById(Integer id) {
        return channelService.load(id);
    }

    public Channel updateChannel(Channel channel) {
        User creator = userService.loadAuthenticated();

        if (channelService.exists(channel.getId())) {
            Channel editChannel = channelService.load(channel.getId());
            editChannel.rename(channel.getName());
            editChannel.setIsPublic(channel.getIsPublic());
            try {
                Channel savedChannel = channelService.save(editChannel);
                logger.info("Channel '{}' updated by '{}'", channel.getName(), creator.getUsername());
                return savedChannel;
            } catch (AccessDeniedException e) {
                logger.info("'{}' tried to update channel '{}' with insufficient rights", creator.getUsername(), channel.getName());
                return null;
            }
        } else {
            logger.info("'{}' tried to update non existing channel '{}'", creator.getUsername(), channel.getName());
            return null;    //name already exists
        }
    }

    public boolean deleteChannel(int id) {
        Channel toDelete = channelService.load(id);
        User currentUser = userService.loadAuthenticated();
        if (toDelete != null && toDelete.getModerators().contains(currentUser)) {
            try {
                channelService.delete(toDelete);
                logger.info("Channel '{}' was deleted by '{}'", id, currentUser.getUsername());
                return true;
            } catch (AccessDeniedException e) {
                logger.info("'{}' tried to delete channel with insufficient rights '{}'", currentUser.getUsername(), id);
                return false;
            }
        } else {
            logger.info("'{}' tried to delete channel '{}'", currentUser.getUsername(), id);
            return false;
        }
    }

    public List<Message> allMessagesFromChannel(int id){
        return new ArrayList<>(channelService.getAllMessagesFromChannel(id));
    }

    public boolean inviteUsers(int channelId, List<String> usernames) {
        try {
            Channel channel = channelService.load(channelId);
            Set<User> users = usernames.stream().map(userService::load).collect(Collectors.toSet());
            if (channel.invite(users)) {
                return channelService.save(channel) != null;
            } else return false;
        } catch (Exception e) {
            throw e;
        }
    }

    public Publisher<Set<Channel>> invitations() {
        User user = userService.loadAuthenticated();
        if (user == null) {
            return null;
        }

        logger.info(user.getUsername() + " subscribed to invitations");
        Flowable<Channel> publisher = ChannelListener.getPublisher();
        //publisher.doOnEach(System.out::println).subscribe();
        return publisher
                .filter(channel -> channel.getInvited().contains(user))
                .map(c -> channelService.findInvitationsOfUser(user));
    }

    public Channel joinChannel(int channelId) {
        User user = userService.loadAuthenticated();
        Channel channel = channelService.load(channelId);
        if (user != null && channel != null) {
            if (channel.join(user)) {
                return channelService.save(channel);
            }
        }
        return null;
    }
}
