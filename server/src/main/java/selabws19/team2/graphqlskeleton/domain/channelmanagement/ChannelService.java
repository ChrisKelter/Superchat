package selabws19.team2.graphqlskeleton.domain.channelmanagement;

import io.reactivex.Flowable;
import org.reactivestreams.Publisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import selabws19.team2.graphqlskeleton.application.model.ChannelDTO;
import selabws19.team2.graphqlskeleton.application.model.UserDTO;
import selabws19.team2.graphqlskeleton.domain.ModelFactory;
import selabws19.team2.graphqlskeleton.domain.authentication.AuthenticationService;
import selabws19.team2.graphqlskeleton.infrastructure.model.Channel;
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

    private final ModelFactory modelFactory;

    public ChannelService(ChannelRepository channelRepository, ChannelUserRepository userRepository, AuthenticationService authenticationService, ModelFactory modelFactory) {
        this.channelRepository = channelRepository;
        this.userRepository = userRepository;
        this.authenticationService = authenticationService;
        this.modelFactory = modelFactory;
    }


    Set<ChannelDTO> findInvitationsOfUser(ChannelUser user) {
        return toDTO(channelRepository.findInvitationsByUser(user));
    }

    boolean exists(int id) {
        return channelRepository.existsById(id);
    }

    public ChannelDTO load(int id) {
        Optional<ChannelDomain> channel = channelRepository.findById(id);
        if (channel.isPresent()) {
            if (isEditor()) {
                return toDTO(channel.get());
            } else {
                ChannelUser currentUser = userRepository.current();
                if (channel.get().users.contains(currentUser) ||
                        channel.get().invited.contains(currentUser))
                {
                    return toDTO(channel.get());
                }
            }
        }
        return null;
    }

    private ChannelDTO save(ChannelDomain channel) {
        return toDTO(channelRepository.save(channel));
    }

    public List<ChannelDTO> getAll() {
        if (isEditor()) {
            return toDTO(channelRepository.findAll());
        } else {
            return toDTO(
                    channelRepository.findAll().stream()
                            .filter(c -> c.isPublic ||
                                    c.users.contains(userRepository.current()))
                            .collect(Collectors.toList()));
        }

    }

    public ChannelDTO create(ChannelDTO channelDTO) {
        ChannelDomain channel = toDomain(channelDTO);
        ChannelUser creator = userRepository.current();


        if (channel.name != null && !channel.name.isEmpty()) {
            try {
                channel.moderators.add(creator);
                channel.creator = (creator);
                channel.users.add(creator);
                ChannelDomain savedChannel = channelRepository.save(channel);
                if (savedChannel != null) {
                    logger.info("New channel '{}' created by '{}'", channel.name, creator.username);
                    return toDTO(savedChannel);
                }
            } catch (AccessDeniedException e) {
                logger.info("'{}' tried to create channel '{}' with insufficient rights", creator.username, channel.name);
            }
        } else {
            logger.warn("'{}' tried to create channel without name", creator.username);
        }
        return null;
    }


    /**
     * Can change name of channel and public state
     *
     * @param updated
     * @return
     */
    public ChannelDTO update(ChannelDTO updated) {

        ChannelUser currentUser = userRepository.current();
        Optional<ChannelDomain> originalOptional = channelRepository.findById(updated.id);
        if (originalOptional.isPresent()) {
            try {
                ChannelDomain original = originalOptional.get();
                if (original.moderators.contains(currentUser)) {
                    if (updated.name != null && !updated.name.isEmpty()) {
                        original.name = updated.name;
                    }
                    original.isPublic = updated.isPublic;
                    ChannelDomain saved = channelRepository.save(original);
                    logger.info("Channel '{}' updated by '{}'", saved.name, currentUser.username);
                    return toDTO(saved);
                } else {
                    throw new AccessDeniedException("Current User is not a moderator of this channel!");
                }
            } catch (AccessDeniedException e) {
                logger.info("'{}' tried to update channel '{}' with insufficient rights", currentUser.username, updated.name);
            }
        } else {
            logger.info("'{}' tried to update non existing channel '{}'", currentUser.username, updated.name);
        }
        return null;
    }

    public boolean delete(int id) {
        Optional<ChannelDomain> optional = channelRepository.findById(id);
        ChannelUser currentUser = userRepository.current();
        if (optional.isPresent()) {
            ChannelDomain toDelete = optional.get();
            if (isModeratorOfChannel(toDelete, currentUser)) {
                try {
                    channelRepository.delete(toDelete);
                    logger.info("Channel '{}' was deleted by '{}'", id, currentUser.username);
                    return true;
                } catch (AccessDeniedException e) {
                    logger.info("'{}' tried to delete channel with insufficient rights '{}'", currentUser.username, id);
                    return false;
                }
            } else {
                logger.info("'{}' tried to delete channel with id '{}' but is not moderator of this channel", currentUser.username, id);
                return false;
            }
        } else {
            logger.info("'{}' tried to delete channel with id '{}' that doesn't exist", currentUser.username, id);
            return false;
        }
    }


    public ChannelDTO join(int id) {
        ChannelUser currentUser = userRepository.current();

        Optional<ChannelDomain> optional = channelRepository.findById(id);

        if (currentUser != null && optional.isPresent()) {
            ChannelDomain channel = optional.get();
            if (channel.isPublic || channel.invited.contains(currentUser)) {
                if (channel.users.add(currentUser)) {
                    ChannelDomain joined = channelRepository.save(channel);
                    if (joined != null) {
                        logger.info("'{}' joined channel with id '{}'", currentUser.username, joined.id);
                        return toDTO(joined);
                    } else {
                        logger.error("'{}' failed to join channel with id '{}'", currentUser.username, channel.id);
                    }
                } else {
                    logger.error("'{}' failed to join channel with id '{}'", currentUser.username, channel.id);
                }
            } else {
                logger.info("'{}' tried to join channel with insufficient rights '{}'", currentUser.username, channel.id);
            }
        } else {
            logger.info("'{}' tried to join channel with id '{}' that doesn't exist", currentUser != null ? currentUser.username : "null", id);
        }
        return null;
    }

    /**
     * every time a channel gets updated the user gets a list of all his invitations
     *
     * @return
     */
    public Publisher<Set<ChannelDTO>> invitationSubscription() {
        ChannelUser user = userRepository.current();
        if (user == null) {
            return null;
        }

        logger.info(user.username + " subscribed to invitations");
        Flowable<ChannelDomain> publisher = ChannelListener.getPublisher();
        return publisher
                .filter(channel -> channel.invited.contains(user))
                .map(c -> findInvitationsOfUser(user));
    }

    /**
     * Invites multiple users with given usernames to a channel with given id
     * Fails if current user is not a moderator of this channel
     *
     * @param id        channel id where users get invited to
     * @param invitedUsers users to invite
     * @return true if sucessfully invited
     */
    public boolean invite(int id, List<UserDTO> invitedUsers) {
        ChannelUser currentUser = userRepository.current();
        if (currentUser == null) {
            logger.warn("not authenticated user tried to invite into channel with id '{}'", id);
            return false;
        }

        Optional<ChannelDomain> optional = channelRepository.findById(id);
        if (!optional.isPresent()) {
            logger.warn("'{}' tried to invite into channel that doesn't exist '{}'", currentUser.username, id);
            return false;
        }

        ChannelDomain channel = optional.get();
        if (!isModeratorOfChannel(channel, currentUser)) {
            logger.warn("'{}' tried to invite into channel with insufficient rights '{}'", currentUser.username, id);
            return false;
        }
        try {
            Set<ChannelUser> users = invitedUsers.stream().map(this::toChannelUser).collect(Collectors.toSet());
            if (!channel.invited.addAll(users)) {
                logger.warn("'{}' tried to invite into channel with id '{}' but no new user was added", currentUser.username, id);
                return false;
            }
            ChannelDomain saved = channelRepository.save(channel);
            if (saved == null) {
                logger.error("'{}' tried to invite into channel with id {} but saving failed", currentUser.username, id);
                return false;
            }
            users.forEach(user ->
                    logger.info("'{}' invited {} into channel with id '{}'", currentUser.username, user.username, id));
            return true;
        } catch (AccessDeniedException e) {
            logger.warn("'{}' tried to invite into channel with insufficient rights '{}'", currentUser.username, id);
            return false;
        }
    }



    private boolean isModeratorOfChannel(ChannelDomain channel, ChannelUser user) {
        return channel.moderators.stream()
                .anyMatch(moderator ->
                        moderator.username.equals(user.username));
    }

    private boolean isEditor() {
        return authenticationService.loadAuthenticated().roles.contains(UserRole.CHANNEL_EDITOR);
    }


    ChannelDTO toDTO(ChannelDomain channelDomain) {
        return modelFactory.create(channelDomain, ChannelDTO.class);
    }

    private Set<ChannelDTO> toDTO(Set<ChannelDomain> channelDomainSet) {
        return modelFactory.createSet(channelDomainSet, ChannelDTO.class);
    }

    private List<ChannelDTO> toDTO(List<ChannelDomain> channelDomainSet) {
        return modelFactory.createList(channelDomainSet, ChannelDTO.class);
    }

    private ChannelDomain toDomain(ChannelDTO channelDTO) {
        return modelFactory.create(channelDTO, ChannelDomain.class);
    }
    private ChannelUser toChannelUser(UserDTO userDTO) {
        return modelFactory.create(userDTO, ChannelUser.class);
    }

}
