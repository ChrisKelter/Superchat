package selabws19.team2.graphqlskeleton.data.channel;

import graphql.schema.DataFetcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.data.user.User;
import selabws19.team2.graphqlskeleton.data.user.UserService;

import java.util.Collections;
import java.util.Map;

/**
 * ChannelDataFetcher bridges between persistence and graphql for channel
 *
 * @author Oskar Neuhuber
 */
@Component
public class ChannelDataFetcher {
    @Autowired
    private ChannelService channelService;

    @Autowired
    private UserService userService;

    private final Logger logger = LoggerFactory.getLogger(ChannelDataFetcher.class);

    public DataFetcher<Channel> getChannelByName = environment -> {
        String name = environment.getArgument("name");
        return channelService.load(name);
    };

    public DataFetcher getAllChannels = environment -> {
        return channelService.getAllChannels();
    };


    public DataFetcher createChannel = environment -> {
        Map<String, Object> data = environment.getArgument("input");
        String name = (String) data.get("name");
        Boolean isPublic = (Boolean) data.get("isPublic");
        User creator = userService.loadAuthenticated();

        if (!channelService.exists(name)) {
            Channel newChannel = new Channel();
            newChannel.setName(name);
            newChannel.setPublic(isPublic);
            newChannel.setCreator(creator);
            newChannel.setModerators(Collections.singleton(creator));
            newChannel.setUsers(Collections.singleton(creator));
            try{
                Channel savedChannel = channelService.save(newChannel);
                logger.info("New channel '{}' created by '{}'", name, creator.getUsername());
                return savedChannel;
            }catch (AccessDeniedException e){
                logger.info("'{}' tried to create channel '{}' with insufficient rights", creator.getUsername(), name);
                return null;
            }
        } else {
            logger.info("'{}' tried to create existing channel '{}'", creator.getUsername(), name);
            return null;    //name already exists
        }
    };

    public DataFetcher updateChannel = environment -> {
        Map<String, Object> data = environment.getArgument("input");
        String name = (String) data.get("name");
        Boolean isPublic = (Boolean) data.get("isPublic");
        User creator = userService.loadAuthenticated();

        if (channelService.exists(name)) {
            Channel editChannel = channelService.load(name);
            editChannel.setName(name);
            editChannel.setPublic(isPublic);
            try{
                Channel savedChannel = channelService.save(editChannel);
                logger.info("Channel '{}' updated by '{}'", name, creator.getUsername());
                return savedChannel;
            }catch (AccessDeniedException e){
                logger.info("'{}' tried to update channel '{}' with insufficient rights", creator.getUsername(), name);
                return null;
            }
        } else {
            logger.info("'{}' tried to update non existing channel '{}'", creator.getUsername(), name);
            return null;    //name already exists
        }
    };

    public DataFetcher deleteChannel = environment -> {
        String name = environment.getArgument("name");
        Channel toDelete = channelService.load(name);
        User currentUser = userService.loadAuthenticated();
        if (toDelete!=null && toDelete.getModerators().contains(currentUser)) {
            try {
                channelService.delete(toDelete);
                logger.info("Channel '{}' was deleted by '{}'", name, currentUser.getUsername());
                return true;
            } catch (AccessDeniedException e) {
                logger.info("'{}' tried to delete channel '{}'", currentUser.getUsername(), name);
                return false;
            }
        } else {
            logger.info("'{}' tried to delete channel '{}'", currentUser.getUsername(), name);
            return false;
        }
    };
}
