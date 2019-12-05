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
import selabws19.team2.graphqlskeleton.infrastructure.model.User;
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
    private final ChannelUserFactory userFactory;

    private final ChannelUserRepository userRepository;

    private final AuthenticationService authenticationService;
    private final UserUtil userService;

    public ChannelResolver(
            ChannelService channelService,
            ChannelUserFactory userFactory,
            AuthenticationService authenticationService, ChannelUserRepository channelUserRepository)
            UserUtil userService
    )
    {
        this.channelService = channelService;
        this.authenticationService = authenticationService;
        this.userFactory = userFactory;
        this.userRepository = channelUserRepository;
    }

    public ManagedChannel channelByName(String name) {
        return channelService.load(name);
    }

    public List<ManagedChannel> allChannels() {
        return new ArrayList<>(channelService.getAll());
    }

    @PreAuthorize("hasAuthority('CHANNEL_EDITOR')")
    public ManagedChannel createChannel(ManagedChannel channel) {
        ChannelUser creator = userRepository.current();

        if (!channelService.exists(channel.id)) {
            try {
                ManagedChannel savedChannel = channelService.save(channel);
                logger.info("New channel '{}' created by '{}'", channel.name, creator.getUsername());
                return savedChannel;
            } catch (AccessDeniedException e) {
                logger.info("'{}' tried to create channel '{}' with insufficient rights", creator.getUsername(), channel.name);
                return null;
            }
        } else {
            logger.info("'{}' tried to create existing channel '{}'", creator.getUsername(), channel.name);
            return null;    //name already exists
        }
    }

    public ManagedChannel channelById(Integer id) {
        return channelService.load(id);
    }

    public ManagedChannel updateChannel(ManagedChannel channel) {
        ChannelUser creator = userRepository.current();

        if (channelService.exists(channel.id)) {
            try {
                ManagedChannel savedChannel = channelService.save(channel);
                logger.info("Channel '{}' updated by '{}'", channel.name, creator.getUsername());
                return savedChannel;
            } catch (AccessDeniedException e) {
                logger.info("'{}' tried to update channel '{}' with insufficient rights", creator.getUsername(), channel.name);
                return null;
            }
        } else {
            logger.info("'{}' tried to update non existing channel '{}'", creator.getUsername(), channel.name);
            return null;    //name already exists
        }
    }

    public boolean deleteChannel(int id) {
        ManagedChannel toDelete = channelService.load(id);
        // FIXME
        AuthUser currentUser = authenticationService.loadAuthenticated();
        if (toDelete != null && toDelete.moderators.stream().anyMatch(channelUser -> channelUser.getUsername().equals(currentUser.getUsername()))) {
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

    public boolean inviteUsers(int channelId, List<String> usernames) {
        try {
            ManagedChannel channel = channelService.load(channelId);
            Set<ChannelUser> users = usernames.stream().map(userRepository::load).collect(Collectors.toSet());
            if (channel.invited.addAll(users)) {
                return channelService.save(channel) != null;
            } else return false;
        } catch (Exception e) {
            throw e;
        }
    }

    public Publisher<Set<ManagedChannel>> invitations() {
        ChannelUser user = userRepository.current();
        if (user == null) {
            return null;
        }

        logger.info(user.getUsername() + " subscribed to invitations");
        Flowable<ManagedChannel> publisher = ChannelListener.getPublisher();
        //publisher.doOnEach(System.out::println).subscribe();
        return publisher
                .filter(channel -> channel.invited.contains(user))
                .map(c -> channelService.findInvitationsOfUser(user));
    }

    public ManagedChannel joinChannel(int channelId) {
        ChannelUser user = userRepository.current();
        ManagedChannel channel = channelService.load(channelId);
        if (user != null && channel != null) {
            if (channel.users.add(user)) {
                return channelService.save(channel);
            }
        }
        return null;
    }
}
