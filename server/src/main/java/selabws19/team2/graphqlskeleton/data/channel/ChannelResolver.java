package selabws19.team2.graphqlskeleton.data.channel;

import com.coxautodev.graphql.tools.GraphQLMutationResolver;
import com.coxautodev.graphql.tools.GraphQLQueryResolver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.data.message.Message;
import selabws19.team2.graphqlskeleton.data.user.User;
import selabws19.team2.graphqlskeleton.data.user.UserService;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * ChannelResolver bridges between persistence and graphql for channel
 * @author Oskar Neuhuber
 */
@Component
public class ChannelResolver implements GraphQLQueryResolver, GraphQLMutationResolver {
    private final Logger logger = LoggerFactory.getLogger(ChannelResolver.class);
    private final ChannelService channelService;
    private final UserService userService;

    public ChannelResolver(
            ChannelService channelService,
            UserService userService
    ) {
        this.channelService = channelService;
        this.userService = userService;
    }

    public Channel channelByName(String name) {
        return channelService.load(name);
    }

    public List<Channel> allChannels() {
        return new ArrayList<>(channelService.getAllChannels());
    }


    public Channel createChannel(Channel channel) {
        User creator = userService.loadAuthenticated();

        if (!channelService.exists(channel.getId())) {
            Channel newChannel = new Channel();
            newChannel.setName(channel.getName());
            newChannel.setIsPublic(channel.getIsPublic());
            newChannel.setCreator(creator);
            newChannel.setModerators(Collections.singleton(creator));
            newChannel.setUsers(Collections.singleton(creator));
            try{
                Channel savedChannel = channelService.save(newChannel);
                logger.info("New channel '{}' created by '{}'", channel.getName(), creator.getUsername());
                return savedChannel;
            }catch (AccessDeniedException e){
                logger.info("'{}' tried to create channel '{}' with insufficient rights", creator.getUsername(), channel.getName());
                return null;
            }
        } else {
            logger.info("'{}' tried to create existing channel '{}'", creator.getUsername(), channel.getName());
            return null;    //name already exists
        }
    }

    public Channel updateChannel(Channel channel) {
        User creator = userService.loadAuthenticated();

        if (channelService.exists(channel.getId())) {
            Channel editChannel = channelService.load(channel.getId());
            editChannel.setName(channel.getName());
            editChannel.setIsPublic(channel.getIsPublic());
            try{
                Channel savedChannel = channelService.save(editChannel);
                logger.info("Channel '{}' updated by '{}'", channel.getName(), creator.getUsername());
                return savedChannel;
            }catch (AccessDeniedException e){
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
        if (toDelete!=null && toDelete.getModerators().contains(currentUser)) {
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
}
