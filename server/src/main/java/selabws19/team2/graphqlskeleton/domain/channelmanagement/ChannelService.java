package selabws19.team2.graphqlskeleton.domain.channelmanagement;

import io.reactivex.Flowable;
import org.reactivestreams.Publisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import selabws19.team2.graphqlskeleton.domain.authentication.AuthenticationService;
import selabws19.team2.graphqlskeleton.infrastructure.model.UserRole;

import java.io.Serializable;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;


@Service
public class ChannelService implements Serializable {
    private final ChannelRepository channelRepository;
    private final ChannelUserRepository userRepository;
    private final AuthenticationService authenticationService;
    private Logger logger = LoggerFactory.getLogger(ChannelService.class);
    private ChannelFactory channelFactory;

    public ChannelService(ChannelRepository channelRepository, ChannelUserRepository userRepository, AuthenticationService authenticationService) {
        this.channelRepository = channelRepository;
        this.userRepository = userRepository;
        this.authenticationService = authenticationService;
    }


    Set<ChannelDomain> findInvitationsOfUser(ChannelUser user) {
        return channelRepository.findInvitationsByUser(user);
    }

    boolean exists(int id) {
        return channelRepository.existsById(id);
    }

    ChannelDomain load(int id) {
        Optional<ChannelDomain> channel = channelRepository.findById(id);
        if (channel.isPresent()) {
            if (isEditor()) {
                return channel.get();
            } else {
                ChannelUser currentUser = userRepository.current();
                if (channel.get().getUsers().contains(currentUser) ||
                        channel.get().getInvited().contains(currentUser))
                {
                    return channel.get();
                }
            }
        }
        return null;
    }

    ChannelDomain save(ChannelDomain channel) {
        return channelRepository.save(channel);
    }

    List<ChannelDomain> getAll() {
        if (isEditor()) {
            return channelRepository.findAll();
        } else {
            return channelRepository.findAll().stream()
                    .filter(channel ->
                            channel.isPublic() ||
                                    channel.getUsers().contains(userRepository.current()))
                    .collect(Collectors.toList());
        }

    }

    public ChannelDomain create(ChannelDomain channel) {
        ChannelUser creator = userRepository.current();
        if (channel.getName() != null && !channel.getName().isEmpty()) {
            try {
                channel.getModerators().add(creator);
                channel.setCreator(creator);
                channel.getUsers().add(creator);
                ChannelDomain savedChannel = save(channel);
                logger.info("New channel '{}' created by '{}'", channel.getName(), creator.getUsername());
                return savedChannel;
            } catch (AccessDeniedException e) {
                logger.info("'{}' tried to create channel '{}' with insufficient rights", creator.getUsername(), channel.getName());
            }
        } else {
            logger.warn("'{}' tried to create channel without name", creator.getUsername());
        }
        return null;
    }


    /**
     * Can change name of channel and public state
     */
    public ChannelDomain update(ChannelDomain updated) {

        ChannelUser currentUser = userRepository.current();

        if (exists(updated.getId())) {
            try {
                ChannelDomain original = load(updated.getId());
                if (original.getModerators().contains(currentUser)) {
                    if (updated.getName() != null && !updated.getName().isEmpty()) {
                        original.setName(updated.getName());
                    }
                    original.setIsPublic(updated.isPublic());
                    ChannelDomain saved = save(original);
                    logger.info("Channel '{}' updated by '{}'", saved.getName(), currentUser.getUsername());
                    return saved;
                } else {
                    throw new AccessDeniedException("Current User is not a moderator of this channel!");
                }
            } catch (AccessDeniedException e) {
                logger.info("'{}' tried to update channel '{}' with insufficient rights", currentUser.getUsername(), updated.getName());
            }
        } else {
            logger.info("'{}' tried to update non existing channel '{}'", currentUser.getUsername(), updated.getName());
        }
        return null;
    }

    public boolean delete(int id) {
        ChannelDomain toDelete = load(id);
        ChannelUser currentUser = userRepository.current();
        if (toDelete != null) {
            if (isModeratorOfChannel(toDelete, currentUser)) {
                try {
                    channelRepository.delete(toDelete);
                    logger.info("Channel '{}' was deleted by '{}'", id, currentUser.getUsername());
                    return true;
                } catch (AccessDeniedException e) {
                    logger.info("'{}' tried to delete channel with insufficient rights '{}'", currentUser.getUsername(), id);
                    return false;
                }
            } else {
                logger.info("'{}' tried to delete channel with id '{}' but is not moderator of this channel", currentUser.getUsername(), id);
                return false;
            }
        } else {
            logger.info("'{}' tried to delete channel with id '{}' that doesn't exist", currentUser.getUsername(), id);
            return false;
        }
    }


    public ChannelDomain join(int channelId) {
        ChannelUser currentUser = userRepository.current();
        ChannelDomain channel = load(channelId);
        if (currentUser != null && channel != null) {
            if (channel.isPublic() || channel.getInvited().contains(currentUser)) {
                if (channel.getUsers().add(currentUser)) {
                    ChannelDomain joined = save(channel);
                    if (joined != null) {
                        logger.info("'{}' joined channel with id '{}'", currentUser.getUsername(), joined.getId());
                    } else {
                        logger.error("'{}' failed to join channel with id '{}'", currentUser.getUsername(), channel.getId());
                    }
                    return joined;
                } else {
                    logger.error("'{}' failed to join channel with id '{}'", currentUser.getUsername(), channel.getId());
                }
            } else {
                logger.info("'{}' tried to join channel with insufficient rights '{}'", currentUser.getUsername(), channel.getId());
            }
        } else {
            logger.info("'{}' tried to join channel with id '{}' that doesn't exist", currentUser != null ? currentUser.getUsername() : "null", channelId);
        }
        return null;
    }

    /**
     * every time a channel gets updated the user gets a list of all his invitations
     */
    public Publisher<Set<ChannelDomain>> invitationSubscription() {
        ChannelUser user = userRepository.current();
        if (user == null) {
            return null;
        }

        logger.info(user.getUsername() + " subscribed to invitations");
        Flowable<ChannelDomain> publisher = ChannelListener.getPublisher();
        return publisher
                .filter(channel -> channel.getInvited().contains(user))
                .map(c -> findInvitationsOfUser(user));
    }

    /**
     * Invites multiple users with given usernames to a channel with given id
     * Fails if current user is not a moderator of this channel
     *
     * @param id        channel id where users get invited to
     * @param usernames names of users to invite
     * @return true if sucessfully invited
     */
    public boolean invite(int id, List<String> usernames) {
        ChannelDomain channel = load(id);
        ChannelUser currentUser = userRepository.current();
        if (channel != null && currentUser != null) {
            if (isModeratorOfChannel(channel, currentUser)) {
                try {
                    Set<ChannelUser> users = usernames.stream().map(userRepository::load).collect(Collectors.toSet());
                    if (channel.getInvited().addAll(users)) {
                        ChannelDomain saved = save(channel);
                        if (saved != null) {
                            users.forEach(user ->
                                    logger.info("'{}' invited {} into channel with id '{}'", currentUser.getUsername(), user.getUsername(), id));
                            return true;
                        } else {
                            logger.error("'{}' tried to invite into channel with id {} but saving failed", currentUser.getUsername(), id);
                        }
                    } else {
                        logger.warn("'{}' tried to invite into channel with id '{}' but no new user was added", currentUser.getUsername(), id);
                    }
                } catch (AccessDeniedException e) {
                    logger.warn("'{}' tried to invite into channel with insufficient rights '{}'", currentUser.getUsername(), id);
                }
            } else {
                logger.warn("'{}' tried to invite into channel with insufficient rights '{}'", currentUser.getUsername(), id);
            }
        } else {
            logger.warn("'{}' tried to invite into channel that doesn't exist '{}'", currentUser != null ? currentUser.getUsername() : "null", id);
        }
        return false;
    }

    /**
     * @param channel
     * @param user
     * @return
     */
    private boolean isModeratorOfChannel(ChannelDomain channel, ChannelUser user) {
        return channel.getModerators()
                .stream().anyMatch(moderator ->
                        moderator.getUsername().equals(user.getUsername()));
    }

    private boolean isEditor() {
        return authenticationService.loadAuthenticated().getRoles().contains(UserRole.CHANNEL_EDITOR);
    }
}
