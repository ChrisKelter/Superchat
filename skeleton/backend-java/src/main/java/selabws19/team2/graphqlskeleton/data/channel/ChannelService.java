package selabws19.team2.graphqlskeleton.data.channel;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import selabws19.team2.graphqlskeleton.data.user.User;
import selabws19.team2.graphqlskeleton.data.user.UserRole;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service for accessing and manipulating user data.
 *
 * @author Christopher Kelter
 */
@Service
public class ChannelService implements Serializable {
    @Autowired
    private ChannelRepository channelRepository;

    private Logger logger = LoggerFactory.getLogger(ChannelService.class);

    Channel load(String name) {
        return channelRepository.findFirstByName(name);
    }

    Collection<Channel> getAllChannels() {
        return channelRepository.findAll();
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    Channel save(Channel channel) {
        logger.info("channel {} created", channel.getName());
        return channelRepository.save(channel);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    void delete(Channel channel) {
        channelRepository.delete(channel);
        logger.info("channel {} deleted", channel.getName());
    }

    boolean exists(String name) {
        return channelRepository.existsByName(name);
    }
}
