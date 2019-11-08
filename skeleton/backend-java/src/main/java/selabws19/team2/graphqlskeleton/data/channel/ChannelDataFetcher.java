package selabws19.team2.graphqlskeleton.data.channel;

import graphql.schema.DataFetcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.data.user.User;
import selabws19.team2.graphqlskeleton.data.user.UserService;
import selabws19.team2.graphqlskeleton.graphql.datafetchers.UserDataFetcher;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * UserDataFetcher retrieve data from user
 *
 * @author Christopher Kelter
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
        logger.info("create channel");

        Map<String, Object> data = environment.getArgument("input");
        String name = (String) data.get("name");
        if (!channelService.exists(name)) {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            User creator = userService.load(auth.getName());
            Channel newChannel = new Channel();
            newChannel.setName(name);
            newChannel.setCreator(creator);
            newChannel.setUsers(Collections.singleton(creator));
            return channelService.save(newChannel);
        } else {
            logger.info("channel already existed");
            return null;    //name already exists
        }
    };

    public DataFetcher deleteChannel = environment -> {
        String name = environment.getArgument("name");
        Channel toDelete = channelService.load(name);
        try {
            channelService.delete(toDelete);
            return true;
        } catch (AccessDeniedException e) {
            return false;
        }
    };

}
