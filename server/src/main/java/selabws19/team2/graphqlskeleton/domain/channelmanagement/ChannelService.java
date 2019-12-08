package selabws19.team2.graphqlskeleton.domain.channelmanagement;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import selabws19.team2.graphqlskeleton.application.model.ChannelDTO;
import selabws19.team2.graphqlskeleton.application.model.UserDTO;
import selabws19.team2.graphqlskeleton.domain.authentication.AuthenticationService;
import selabws19.team2.graphqlskeleton.domain2.user.UserRole;

import java.io.Serializable;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;


/**
 * ChannelService offers the functions of the ChannelManagement Domain
 *
 * @author Oskar Neuhuber
 */
@Service
public class ChannelService implements Serializable {
    private final ChannelRepository channelRepository;
    private final ChannelUserRepository userRepository;
    private Logger logger = LoggerFactory.getLogger(ChannelService.class);

    private final Factory factory;

    public ChannelService(ChannelRepository channelRepository, ChannelUserRepository userRepository, AuthenticationService authenticationService, Factory factory) {
        this.channelRepository = channelRepository;
        this.userRepository = userRepository;
        this.factory = factory;
    }

    /**
     * Retrieve all the Channels the current user is invited to
     * @return Set of invited channels
     */
    @PreAuthorize("hasAuthority('USER')")
    public Set<ChannelDTO> invitations() {
        ChannelUser user = userRepository.current();
        logger.info("Getting invitations of {}", user.getUsername());
        return factory.toDTOSet(channelRepository.findInvitationsByUser(user));
    }

    /**
     * Retrieve a Channel by it's id
     * @param id the id of the channel to load
     * @return The loaded Channel, null if not allowed / possible
     */
    public ChannelDTO load(int id) {
        Optional<ChannelDomain> optional = channelRepository.findById(id);
        ChannelUser currentUser = userRepository.current();

        if (!optional.isPresent()) {
            logger.warn("{} tried to access non existing channel with id {}", currentUser.getUsername(), id);
            return null;
        }
        ChannelDomain channel = optional.get();
        if (currentUser.isEditor()) {
            return factory.toDTO(channel);
        }

        boolean isMember = channel.getUsers().contains(currentUser)
                || channel.getInvited().contains(currentUser);
        if (!isMember) {
            logger.warn("{} tried to access channel {} with insufficent rights", currentUser.getUsername(), id);
            return null;
        }
        return factory.toDTO(channel);
    }

    /**
     * Retrieve all Channels that the current user is allowed to view
     * CHANNEL_EDITOR may view all
     * others may view all public, joined and invited
     * @return Set of channels
     */
    public List<ChannelDTO> getAll() {
        ChannelUser currentUser = userRepository.current();
        if (currentUser.isEditor()) {
            return factory.toDTOList(channelRepository.findAll());
        } else {
            return factory.toDTOList(channelRepository.findAll().stream()
                    .filter(c -> c.isPublic() ||
                            c.getUsers().contains(currentUser)||
                            c.getInvited().contains(currentUser))
                    .collect(Collectors.toList()));
        }

    }

    /**
     * Create a new Channel
     * only a CHANNEL_EDITOR may perform this action
     * @param channelDTO the Channel to create
     * @return the created channel, null if not allowed / possible
     */
    @PreAuthorize("hasAuthority('CHANNEL_EDITOR')")
    public ChannelDTO create(ChannelDTO channelDTO) {
        ChannelDomain channel = factory.create(channelDTO, ChannelDomain.class);
        ChannelUser creator = userRepository.current();


        if (channel.getName() == null || channel.getName().isEmpty()) {
            logger.warn("'{}' tried to create channel without name", creator.getUsername());
            return null;
        }
        try {
            channel.addModerator(creator);
            channel.setCreator(creator);
            channel.addUser(creator);
            ChannelDomain savedChannel = channelRepository.save(channel);
            if (savedChannel == null) {
                logger.error("Could not save Channel with id {}", channel.getId());
                return null;
            }
            logger.info("New channel '{}' created by '{}'", channel.getName(), creator.getUsername());
            return factory.toDTO(savedChannel);
        } catch (AccessDeniedException e) {
            logger.info("'{}' tried to create channel '{}' with insufficient rights", creator.getUsername(), channel.getName());
            return null;
        }
    }


    /**
     * Change the name of channel and/or its public state
     * Only a moderator of  that channel may perform this action
     * @param updated The Channel with modified name/public
     * @return the updated Channel, null if  not allowed / possible
     */
    @PreAuthorize("hasAuthority('CHANNEL_EDITOR')")
    public ChannelDTO update(ChannelDTO updated) {

        ChannelUser currentUser = userRepository.current();
        Optional<ChannelDomain> originalOptional = channelRepository.findById(updated.getId());
        if (!originalOptional.isPresent()) {
            logger.info("'{}' tried to update non existing channel '{}'", currentUser.getUsername(), updated.getName());
            return null;
        }
        try {
            ChannelDomain original = originalOptional.get();
            if (!original.getModerators().contains(currentUser)) {
                throw new AccessDeniedException("Current User is not a moderator of this channel!");
            }
            if (updated.getName() != null && !updated.getName().isEmpty()) {
                original.setName(updated.getName());
            }
            original.setPublic(updated.isPublic());
            ChannelDomain saved = channelRepository.save(original);
            logger.info("Channel '{}' updated by '{}'", saved.getName(), currentUser.getUsername());
            return factory.toDTO(saved);
        } catch (AccessDeniedException e) {
            logger.info("'{}' tried to update channel '{}' with insufficient rights", currentUser.getUsername(), updated.getName());
            return null;
        }
    }

    /**
     * Delete a channel
     * @param id the id of the channel to delete
     * @return true if deleted, false if not allowed / possible
     */
    @PreAuthorize("hasAuthority('CHANNEL_EDITOR')")
    public boolean delete(int id) {
        Optional<ChannelDomain> optional = channelRepository.findById(id);
        ChannelUser currentUser = userRepository.current();
        if (!optional.isPresent()) {
            logger.info("'{}' tried to delete channel with id '{}' that doesn't exist", currentUser.getUsername(), id);
            return false;
        }
        ChannelDomain toDelete = optional.get();
        if (!toDelete.isModerator(currentUser)) {
            logger.info("'{}' tried to delete channel with id '{}' but is not moderator of this channel", currentUser.getUsername(), id);
            return false;
        }
        try {
            channelRepository.delete(toDelete);
            logger.info("Channel '{}' was deleted by '{}'", id, currentUser.getUsername());
            return true;
        } catch (AccessDeniedException e) {
            logger.info("'{}' tried to delete channel with insufficient rights '{}'", currentUser.getUsername(), id);
            return false;
        }
    }

    /**
     * Join a channel
     * allowed if channel is public or user is invited
     *
     * @param id The id of the channel to join
     * @return The joined Channel, null if not allowed / possible
     */
    @PreAuthorize("hasAuthority('USER')")
    public ChannelDTO join(int id) {
        ChannelUser currentUser = userRepository.current();

        Optional<ChannelDomain> optional = channelRepository.findById(id);

        if (currentUser == null || !optional.isPresent()) {
            logger.info("'{}' tried to join channel with id '{}' that doesn't exist", currentUser != null ? currentUser.getUsername() : "null", id);
            return null;
        }
        ChannelDomain channel = optional.get();
        if (!channel.join(currentUser)) {
            logger.info("'{}' tried to join channel with insufficient rights '{}'", currentUser.getUsername(), channel.getId());
            return null;
        }
        ChannelDomain joined = channelRepository.save(channel);
        if (joined == null) {
            logger.error("'{}' failed to join channel with id '{}'", currentUser.getUsername(), channel.getId());
            return null;
        }
        logger.info("'{}' joined channel with id '{}'", currentUser.getUsername(), joined.getId());
        return factory.toDTO(joined);
    }

// TODO: Removed for now, add again with manuel push instead of jpa listener
//
//    /**
//     * every time a channel gets updated the user gets a list of all his invitations
//     *
//     * @return
//     **/
//    public Publisher<Set<ChannelDTO>> invitationSubscription() {
//        ChannelUser user = userRepository.current();
//        if (user == null) {
//            return null;
//        }
//
//        logger.info(user.username + " subscribed to invitations");
//        Flowable<ChannelDomain> publisher = ChannelListener.getPublisher();
//        return publisher
//                .filter(channel -> channel.invited.contains(user))
//                .map(c -> findInvitationsOfUser(user));
//    }
    /**
     * Invites multiple users with given usernames to a channel with given id
     * Fails if current user is not a moderator of this channel
     *
     * @param id           channel id where users get invited to
     * @param invitedUsers users to invite
     * @return true if successfully invited
     */
    public boolean invite(int id, Set<UserDTO> invitedUsers) {
        ChannelUser currentUser = userRepository.current();
        if (currentUser == null) {
            logger.warn("not authenticated user tried to invite into channel with id '{}'", id);
            return false;
        }

        Optional<ChannelDomain> optional = channelRepository.findById(id);
        if (!optional.isPresent()) {
            logger.warn("'{}' tried to invite into channel that doesn't exist '{}'", currentUser.getUsername(), id);
            return false;
        }

        ChannelDomain channel = optional.get();

        if (!channel.isModerator(currentUser)) {
            logger.warn("'{}' tried to invite into channel with insufficient rights '{}'", currentUser.getUsername(), id);
            return false;
        }
        try {
            Set<ChannelUser> users = factory.toUserDomainSet(invitedUsers);
            if (!channel.invite(users)) {
                logger.warn("'{}' tried to invite into channel with id '{}' but no new user was added", currentUser.getUsername(), id);
                return false;
            }
            ChannelDomain saved = channelRepository.save(channel);
            if (saved == null) {
                logger.error("'{}' tried to invite into channel with id {} but saving failed", currentUser.getUsername(), id);
                return false;
            }
            users.forEach(user ->
                    logger.info("'{}' invited {} into channel with id '{}'", currentUser.getUsername(), user.getUsername(), id));
            return true;
        } catch (AccessDeniedException e) {
            logger.warn("'{}' tried to invite into channel with insufficient rights '{}'", currentUser.getUsername(), id);
            return false;
        }
    }

    /**
     * Creates a SubChannel in a given Channel
     * @param channelId The id of the Channel where the SubChannel gets created
     * @param name The name of the SubChannel that gets created
     * @return The Channel where the SubChannel was created, null if not allowed / possible
     */
    public ChannelDTO addSubChannel(int channelId, String name) {
        // TODO eroor checking and handling
        ChannelUser currentUser = userRepository.current();
        Optional<ChannelDomain> optional = channelRepository.findById(channelId);
        ChannelDomain channel = optional.get();

        SubChannelDomain subChannel = new SubChannelDomain();
        subChannel.setCreator(currentUser);
        subChannel.setName(name);
        SubChannelDomain savedSubChannel = channelRepository.save(channelRepository.save(subChannel));
        channel.add(savedSubChannel);
        return factory.toDTO(channelRepository.save(channel));
    }

}
