package selabws19.team2.graphqlskeleton.domain.channelmanagement;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import selabws19.team2.graphqlskeleton.application.model.ChannelDTO;
import selabws19.team2.graphqlskeleton.application.model.UserDTO;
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

    private final Factory factory;

    public ChannelService(ChannelRepository channelRepository, ChannelUserRepository userRepository, AuthenticationService authenticationService, Factory factory) {
        this.channelRepository = channelRepository;
        this.userRepository = userRepository;
        this.authenticationService = authenticationService;
        this.factory = factory;
    }


    Set<ChannelDTO> findInvitationsOfUser(ChannelUser user) {
        return factory.toDTOSet(channelRepository.findInvitationsByUser(user));
    }

    boolean exists(int id) {
        return channelRepository.existsById(id);
    }

    public ChannelDTO load(int id) {
        Optional<ChannelDomain> channel = channelRepository.findById(id);
        if (channel.isPresent()) {
            if (isEditor()) {
                return factory.toDTO(channel.get());
            } else {
                ChannelUser currentUser = userRepository.current();
                if (channel.get().getUsers().contains(currentUser) ||
                        channel.get().getInvited().contains(currentUser))
                {
                    return factory.toDTO(channel.get());
                }
            }
        }
        return null;
    }

    private ChannelDTO save(ChannelDomain channel) {
        return factory.toDTO(channelRepository.save(channel));
    }

    public List<ChannelDTO> getAll() {
        if (isEditor()) {
            return toDTO(channelRepository.findAll());
        } else {
            return toDTO(
                    channelRepository.findAll().stream()
                            .filter(c -> c.isPublic() ||
                                    c.getUsers().contains(userRepository.current()))
                            .collect(Collectors.toList()));
        }

    }

    public ChannelDTO create(ChannelDTO channelDTO) {
        ChannelDomain channel = toDomain(channelDTO);
        ChannelUser creator = userRepository.current();


        if (channel.getName() != null && !channel.getName().isEmpty()) {
            try {
                channel.getModerators().add(creator);
                channel.setCreator((creator));
                channel.getUsers().add(creator);
                ChannelDomain savedChannel = channelRepository.save(channel);
                if (savedChannel != null) {
                    logger.info("New channel '{}' created by '{}'", channel.getName(), creator.username);
                    return factory.toDTO(savedChannel);
                }
            } catch (AccessDeniedException e) {
                logger.info("'{}' tried to create channel '{}' with insufficient rights", creator.username, channel.getName());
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
                if (original.getModerators().contains(currentUser)) {
                    if (updated.name != null && !updated.name.isEmpty()) {
                        original.setName(updated.name);
                    }
                    original.setPublic(updated.isPublic);
                    ChannelDomain saved = channelRepository.save(original);
                    logger.info("Channel '{}' updated by '{}'", saved.getName(), currentUser.username);
                    return factory.toDTO(saved);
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
            if (channel.isPublic() || channel.getInvited().contains(currentUser)) {
                if (channel.getUsers().add(currentUser)) {
                    ChannelDomain joined = channelRepository.save(channel);
                    if (joined != null) {
                        logger.info("'{}' joined channel with id '{}'", currentUser.username, joined.getId());
                        return factory.toDTO(joined);
                    } else {
                        logger.error("'{}' failed to join channel with id '{}'", currentUser.username, channel.getId());
                    }
                } else {
                    logger.error("'{}' failed to join channel with id '{}'", currentUser.username, channel.getId());
                }
            } else {
                logger.info("'{}' tried to join channel with insufficient rights '{}'", currentUser.username, channel.getId());
            }
        } else {
            logger.info("'{}' tried to join channel with id '{}' that doesn't exist", currentUser != null ? currentUser.username : "null", id);
        }
        return null;
    }

  /*  *//**
     * every time a channel gets updated the user gets a list of all his invitations
     *
     * @return
     *//*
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
*/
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
            if (!channel.getInvited().addAll(users)) {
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
        return channel.getModerators().stream()
                .anyMatch(moderator ->
                        moderator.username.equals(user.username));
    }

    private boolean isEditor() {
        return authenticationService.loadAuthenticated().roles.contains(UserRole.CHANNEL_EDITOR);
    }


    private List<ChannelDTO> toDTO(List<ChannelDomain> channelDomainSet) {
        return factory.toDTOList(channelDomainSet);
    }

    private ChannelDomain toDomain(ChannelDTO channelDTO) {
        return factory.create(channelDTO, ChannelDomain.class);
    }
    private ChannelUser toChannelUser(UserDTO userDTO) {
        return factory.create(userDTO, ChannelUser.class);
    }

}
