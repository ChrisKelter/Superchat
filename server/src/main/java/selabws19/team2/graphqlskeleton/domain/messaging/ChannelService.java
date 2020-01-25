package selabws19.team2.graphqlskeleton.domain.messaging;

import org.reactivestreams.Publisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import selabws19.team2.graphqlskeleton.domain.ModelFactory;
import selabws19.team2.graphqlskeleton.domain.log.LogEvent;
import selabws19.team2.graphqlskeleton.domain.log.LogService;
import selabws19.team2.graphqlskeleton.domain.messaging.DTO.ChannelDTO;
import selabws19.team2.graphqlskeleton.domain.user.UserDTO;

import java.io.Serializable;
import java.util.Collections;
import java.util.Objects;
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
    private final ChannelRepository repository;
    private Logger logger = LoggerFactory.getLogger(ChannelService.class);

    private final ChannelFactory channelFactory;
    private final UserFactory userFactory;
    private final InvitationListener invitationListener;
    private final ChannelListener channelListener;
    private final LogService logService;


    public ChannelService(ChannelFactory channelFactory, ChannelRepository repository, UserFactory userFactory, InvitationListener invitationListener,
                          LogService logService, ChannelListener channelListener) {
        this.channelFactory = channelFactory;
        this.repository = repository;
        this.userFactory = userFactory;
        this.invitationListener = invitationListener;
        this.logService = logService;
        this.channelListener = channelListener;
    }

    /**
     * Retrieve all the Channels the current user is invited to
     *
     * @return Set of invited channels
     */
    @PreAuthorize("isFullyAuthenticated()")
    public Set<ChannelDTO> invitations() {
        MessagingUser user = AuthUtil.currentUser();
        logger.info("Getting invitations of {}", user.getUsername());
        return channelFactory.createDTOSet(repository.findInvitationsByInvitedContains(user));
    }

    @PreAuthorize("isFullyAuthenticated()")
    public Set<ChannelDTO> invitationsByUser(UserDTO userDTO) {
        MessagingUser user = ModelFactory.create(userDTO, MessagingUser.class);
        return channelFactory.createDTOSet(repository.findInvitationsByInvitedContains(user));
    }

    /**
     * Retrieve a Channel by it's id
     *
     * @param id the id of the channel to load
     * @return The loaded Channel, null if not allowed / possible
     */
    public ChannelDTO load(int id) {
        Optional<Channel> optional = repository.findById(id);
        MessagingUser currentUser = AuthUtil.currentUser();

        if (!optional.isPresent()) {
            logger.warn("{} tried to access non existing channel with id {}", currentUser.getUsername(), id);
            return null;
        }
        Channel channel = optional.get();
        if (AuthUtil.isEditor()) {
            return channelFactory.createDTO(channel);
        }

        boolean allowedToAccess = channel.getUsers().contains(currentUser)
                || channel.getInvited().contains(currentUser)
                || channel.getIsPublic();
        if (!allowedToAccess) {
            logger.warn("{} tried to access channel {} with insufficent rights", currentUser.getUsername(), id);
            return null;
        }
        return channelFactory.createDTO(channel);
    }

    /**
     * Retrieve all Channels that the current user is allowed to view
     * CHANNEL_EDITOR may view all
     * others may view all public, joined and invited
     *
     * @return Set of channels
     */
    public Set<ChannelDTO> getAll() {
        MessagingUser currentUser = AuthUtil.currentUser();
        if (AuthUtil.isEditor()) {
            return channelFactory.createDTOSet(repository.findAll());
        } else {
            return channelFactory.createDTOSet(repository.findAll().stream()
                    .filter(c -> c.getIsPublic() ||
                            c.getUsers().contains(currentUser) ||
                            c.getInvited().contains(currentUser))
                    .collect(Collectors.toSet()));
        }

    }


    /**
     * Create a new Channel
     * only a CHANNEL_EDITOR may perform this action
     *
     * @param channelDTO the Channel to create
     * @return the created channel, null if not allowed / possible
     */
    @PreAuthorize("hasAuthority('CHANNEL_EDITOR')")
    public ChannelDTO create(ChannelDTO channelDTO) {
        Channel channel = channelFactory.crateDomain(channelDTO);
        MessagingUser creator = AuthUtil.currentUser();

        // default of channel is non public
        if (channel.getIsPublic() == null) {
            channel.setIsPublic(false);
        }
        // default of channel is non blocked
        if (channel.getIsPublic() == null) {
            channel.setIsBlocked(false);
        }

        if (channel.getName() == null || channel.getName().isEmpty()) {
            logger.warn("'{}' tried to create channel without name", creator.getUsername());
            return null;
        }
        try {
            channel.setCreator(creator);
            channel.addUser(creator);
            channel.addModerators(Collections.singleton(creator));
            Channel savedChannel = repository.save(channel);
            channelListener.onChannelUpdate(savedChannel);
            logger.info("New channel '{}' created by '{}'", channel.getName(), creator.getUsername());
            return channelFactory.createDTO(savedChannel);
        } catch (AccessDeniedException e) {
            logger.info("'{}' tried to create channel '{}' with insufficient rights", creator.getUsername(), channel.getName());
            return null;
        }
    }


    /**
     * Change the name of channel
     * and/or its public state
     * and/or its blocked state
     * Only a moderator of  that channel may perform this action
     *
     * @param updated The Channel with modified name/public
     * @return the updated Channel, null if  not allowed / possible
     */
    @PreAuthorize("hasAuthority('CHANNEL_EDITOR')")
    public ChannelDTO update(ChannelDTO updated) {

        MessagingUser currentUser = AuthUtil.currentUser();
        Optional<Channel> originalOptional = repository.findById(updated.getId());
        if (!originalOptional.isPresent()) {
            logger.info("'{}' tried to update non existing channel '{}'", currentUser.getUsername(), updated.getName());
            return null;
        }
        try {
            Channel original = originalOptional.get();
            if (!original.getModerators().contains(currentUser)) {
                throw new AccessDeniedException("Current User is not a moderator of this channel!");
            }
            if (updated.getName() != null && !updated.getName().isEmpty()) {
                original.setName(updated.getName());
            }
            original.setIsPublic(updated.getIsPublic());
            original.setIsBlocked(updated.getIsBlocked());
            Channel saved = repository.save(original);
            channelListener.onChannelUpdate(saved);
            logger.info("Channel '{}' updated by '{}'", saved.getName(), currentUser.getUsername());
            return channelFactory.createDTO(saved);
        } catch (AccessDeniedException e) {
            logger.info("'{}' tried to update channel '{}' with insufficient rights", currentUser.getUsername(), updated.getName());
            return null;
        }
    }

    /**
     * Delete a channel
     *
     * @param id the id of the channel to delete
     * @return true if deleted, false if not allowed / possible
     */
    @PreAuthorize("hasAuthority('CHANNEL_EDITOR')")
    public boolean delete(int id) {
        Optional<Channel> optional = repository.findById(id);
        MessagingUser currentUser = AuthUtil.currentUser();
        if (!optional.isPresent()) {
            logger.info("'{}' tried to delete channel with id '{}' that doesn't exist", currentUser.getUsername(), id);
            return false;
        }
        Channel toDelete = optional.get();
        if (!toDelete.isModerator(currentUser)) {
            logger.info("'{}' tried to delete channel with id '{}' but is not moderator of this channel", currentUser.getUsername(), id);
            return false;
        }
        try {
            repository.delete(toDelete);
            channelListener.onChannelUpdate(toDelete);
            logger.info("Channel '{}' was deleted by '{}'", id, currentUser.getUsername());
            logService.log(currentUser.getUsername(), LogEvent.CHANNEL_DELETE, "deleted channel "+id);
            invitationListener.onInvitationUpdate(currentUser);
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
        MessagingUser currentUser = AuthUtil.currentUser();

        Optional<Channel> optional = repository.findById(id);

        if (!optional.isPresent()) {
            logger.info("'{}' tried to join channel with id '{}' that doesn't exist", currentUser.getUsername(), id);
            return null;
        }
        Channel channel = optional.get();
        if (!channel.join(currentUser)) {
            logger.info("'{}' tried to join channel with insufficient rights '{}'", currentUser.getUsername(), channel.getId());
            return null;
        }
        Channel joined = repository.save(channel);
        invitationListener.onInvitationUpdate(currentUser);
        channelListener.onChannelUpdate(joined);
        logger.info("'{}' joined channel with id '{}'", currentUser.getUsername(), joined.getId());
        return channelFactory.createDTO(joined);
    }

    /**
     * Gets the set of all channels a user is invited to.
     * updates everytime the invitation status of that user to a channel changes
     */
    @PreAuthorize("isAuthenticated()")
    public Publisher<Set<ChannelDTO>> invitationSubscription() {
        MessagingUser currentUser = AuthUtil.currentUser();
        return invitationListener.getInvitationUpdatesByUser(currentUser)
                .map(user -> {
                    Set<ChannelDTO> invitations = invitations(currentUser);
                    logger.info(currentUser.getUsername() + " has " + invitations.size() + " invitations");
                    return invitations;
                }).startWith(invitations(currentUser));
    }

    /**
     * Gets the set of all channels a user may access
     * updates everytime the invitation status of that user to a channel changes
     */
    @PreAuthorize("isAuthenticated()")
    public Publisher<Boolean> channelSubscription() {
        MessagingUser currentUser = AuthUtil.currentUser();
        logger.info("{} subscribed to channel updates", currentUser.getUsername());
        return channelListener.getChannelUpdates()
                .map(Objects::nonNull).startWith(true);
    }

    private Set<ChannelDTO> invitations(MessagingUser user) {
        return channelFactory.createDTOSet(repository.findInvitationsByInvitedContains(user));
    }

    /**
     * Invites multiple users with given usernames to a channel with given id
     * Fails if current user is not a moderator of this channel
     *
     * @param id           channel id where users get invited to
     * @param invitedUsers users to invite
     * @return true if successfully invited
     */
    public boolean invite(int id, Set<UserDTO> invitedUsers) {
        MessagingUser currentUser = AuthUtil.currentUser();

        Optional<Channel> optional = repository.findById(id);
        if (!optional.isPresent()) {
            logger.warn("'{}' tried to invite into channel that doesn't exist '{}'", currentUser.getUsername(), id);
            return false;
        }

        Channel channel = optional.get();

        if (!channel.isModerator(currentUser)) {
            logger.warn("'{}' tried to invite into channel with insufficient rights '{}'", currentUser.getUsername(), id);
            return false;
        }
        try {
            Set<MessagingUser> users = userFactory.createDomainSet(invitedUsers);
            if (!channel.invite(users)) {
                logger.warn("'{}' tried to invite into channel with id '{}' but no new user was added", currentUser.getUsername(), id);
                return false;
            }
            Channel saved = repository.save(channel);
            Set<MessagingUser> invited = saved.getInvited();
            invited.retainAll(users);
            invited.forEach(user -> {
                logger.info("'{}' invited {} into channel with id '{}'", currentUser.getUsername(), user.getUsername(), id);
                invitationListener.onInvitationUpdate(user);
            });
            return true;
        } catch (AccessDeniedException e) {
            logger.warn("'{}' tried to invite into channel with insufficient rights '{}'", currentUser.getUsername(), id);
            return false;
        }
    }

    /**
     * Removes users with given usernames from invitations to a channel with given id
     * Fails if current user is not a moderator of this channel
     *
     * @param id             channel id where users get invited to
     * @param unInvitedUsers users to invite
     * @return true if successfully invited
     */
    public boolean unInvite(int id, Set<UserDTO> unInvitedUsers) {
        MessagingUser currentUser = AuthUtil.currentUser();
        Optional<Channel> optional = repository.findById(id);
        if (!optional.isPresent()) {
            logger.warn("'{}' tried to uninvite from channel that doesn't exist '{}'", currentUser.getUsername(), id);
            return false;
        }
        Channel channel = optional.get();
        if (!channel.isModerator(currentUser)) {
            logger.warn("'{}' tried to uninvite from channel with insufficient rights '{}'", currentUser.getUsername(), id);
            return false;
        }
        try {
            Set<MessagingUser> unInvited = userFactory.createDomainSet(unInvitedUsers);
            if (!channel.unInvite(unInvited)) {
                logger.warn("'{}' tried to uninvite from channel with id '{}' but no new user was removed", currentUser.getUsername(), id);
                return false;
            }
            Channel saved = repository.save(channel);
            Set<MessagingUser> invited = saved.getInvited();
            unInvited.removeAll(invited);
            unInvited.forEach(user -> {
                logger.info("'{}' uninvited {} from channel with id '{}'", currentUser.getUsername(), user.getUsername(), id);
                invitationListener.onInvitationUpdate(user);
            });
            return true;
        } catch (AccessDeniedException e) {
            logger.warn("'{}' tried to uninvite from channel with insufficient rights '{}'", currentUser.getUsername(), id);
            return false;
        }
    }

    /**
     * Removes own invitation from a given channel
     * @param id
     * @return
     */
    public boolean removeInvitation(int id) {
        MessagingUser currentUser = AuthUtil.currentUser();
        Optional<Channel> optional = repository.findById(id);
        if (!optional.isPresent()) {
            logger.warn("'{}' tried to uninvite from channel that doesn't exist '{}'", currentUser.getUsername(), id);
            return false;
        }
        Channel channel = optional.get();
        boolean removed = channel.unInvite(Collections.singleton(currentUser));
        if (removed) {
            repository.save(channel);
            logger.info("{} removed his invitation to channel {}", currentUser.getUsername(), channel.id);
            invitationListener.onInvitationUpdate(currentUser);
        } else {
            logger.warn("{} tried to remove his invitation to channel {}", currentUser.getUsername(), channel.id);
        }
        return removed;
    }

    public boolean addModerators(int id, Set<UserDTO> moderators) {
        MessagingUser currentUser = AuthUtil.currentUser();

        Optional<Channel> optional = repository.findById(id);
        if (!optional.isPresent()) {
            logger.warn("'{}' tried to add moderators to channel that doesn't exist '{}'", currentUser.getUsername(), id);
            return false;
        }

        Channel channel = optional.get();

        if (!channel.isModerator(currentUser)) {
            logger.warn("'{}' tried to add moderators to channel with insufficient rights '{}'", currentUser.getUsername(), id);
            return false;
        }
        try {
            Set<MessagingUser> moderatorUsers = userFactory.createDomainSet(moderators);
            if (!channel.addModerators(moderatorUsers)) {
                logger.warn("'{}' tried to add moderator to channel with id '{}' but no new user was added", currentUser.getUsername(), id);
                return false;
            }
            Channel saved = repository.save(channel);
            Set<MessagingUser> savedModerators = saved.getModerators();
            moderatorUsers.retainAll(savedModerators);
            moderatorUsers.forEach(user ->
                    logger.info("'{}' added {} as moderator to channel with id '{}'", currentUser.getUsername(), user.getUsername(), id));
            return true;
        } catch (AccessDeniedException e) {
            logger.warn("'{}' tried to uninvite from channel with insufficient rights '{}'", currentUser.getUsername(), id);
            return false;
        }
    }


    public boolean removeModerators(int id, Set<UserDTO> moderators) {
        MessagingUser currentUser = AuthUtil.currentUser();

        Optional<Channel> optional = repository.findById(id);
        if (!optional.isPresent()) {
            logger.warn("'{}' tried to remove moderators from channel that doesn't exist '{}'", currentUser.getUsername(), id);
            return false;
        }

        Channel channel = optional.get();

        if (!channel.isModerator(currentUser)) {
            logger.warn("'{}' tried to remove moderators from channel with insufficient rights '{}'", currentUser.getUsername(), id);
            return false;
        }
        try {
            Set<MessagingUser> moderatorUsers = userFactory.createDomainSet(moderators);
            if (!channel.removeModerators(moderatorUsers)) {
                logger.warn("'{}' tried to remove all moderators from channel with id '{}'", currentUser.getUsername(), id);
                return false;
            }
            Channel saved = repository.save(channel);
            Set<MessagingUser> savedModerators = saved.getModerators();
            moderatorUsers.removeAll(savedModerators);
            moderatorUsers.forEach(user ->
                    logger.info("'{}' removed {} as moderator to channel with id '{}'", currentUser.getUsername(), user.getUsername(), id));
            return true;
        } catch (AccessDeniedException e) {
            logger.warn("'{}' tried to remove moderator from channel with insufficient rights '{}'", currentUser.getUsername(), id);
            return false;
        }
    }


    public boolean removeUsers(int id, Set<UserDTO> toRemove) {
        MessagingUser currentUser = AuthUtil.currentUser();

        Optional<Channel> optional = repository.findById(id);
        if (!optional.isPresent()) {
            logger.warn("'{}' tried to remove users from channel that doesn't exist '{}'", currentUser.getUsername(), id);
            return false;
        }

        Channel channel = optional.get();

        if (!(channel.isModerator(currentUser)) && !(toRemove.size() == 1 && toRemove.iterator().next().username.equals(currentUser.getUsername()))) {
            logger.warn("'{}' tried to remove users from channel with insufficient rights '{}'", currentUser.getUsername(), id);
            return false;
        }
        try {
            Set<MessagingUser> usersToRemove = userFactory.createDomainSet(toRemove);
            if (!channel.removeUsers(usersToRemove)) {
                logger.warn("'{}' tried to remove all moderators from channel with id '{}'", currentUser.getUsername(), id);
                return false;
            }
            Channel saved = repository.save(channel);
            Set<MessagingUser> savedModerators = saved.getModerators();
            usersToRemove.removeAll(savedModerators);
            usersToRemove.forEach(user ->
                    logger.info("'{}' removed {} as user from channel with id '{}'", currentUser.getUsername(), user.getUsername(), id));
            return true;
        } catch (AccessDeniedException e) {
            logger.warn("'{}' tried to remove user from channel with insufficient rights '{}'", currentUser.getUsername(), id);
            return false;
        }


    }


    /**
     * Creates a SubChannel in a given Channel
     *
     * @param channelId The id of the Channel where the SubChannel gets created
     * @param name      The name of the SubChannel that gets created
     * @return The Channel where the SubChannel was created, null if not allowed / possible
     */
    public ChannelDTO addSubChannel(int channelId, String name) {
        // TODO eroor checking and handling
        MessagingUser currentUser = AuthUtil.currentUser();
        Optional<Channel> optional = repository.findById(channelId);
        Channel channel = optional.get();

        Channel subChannel = new Channel();
        subChannel.setName(name);
        subChannel.setCreator(currentUser);

        subChannel.setIsPublic(channel.getIsPublic());
        subChannel.setIsBlocked(channel.getIsBlocked());
        subChannel.setUsers(channel.getUsers());
        subChannel.setModerators(channel.getModerators());
        channel.add(subChannel);
        channelListener.onChannelUpdate(subChannel);
        return channelFactory.createDTO(repository.save(channel));
    }

}
