package selabws19.team2.graphqlskeleton.data.channel;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import selabws19.team2.graphqlskeleton.data.message.Message;

import java.io.Serializable;
import java.util.Collection;

/**
 * Service for accessing and manipulating channel data.
 *
 * @author Neuhuber Oskar
 */
@Service
public class ChannelService implements Serializable {
    @Autowired
    private ChannelRepository channelRepository;

    private Logger logger = LoggerFactory.getLogger(ChannelService.class);

    Channel load(String name) {
        return channelRepository.findFirstByName(name);
    }

    public Channel load(int id){
        return channelRepository.findById(id).orElse(null);
    }

    Collection<Channel> getAllChannels() {
        return channelRepository.findAll();
    }

    @PreAuthorize("hasAuthority('CHANNEL_EDITOR')")
    public Channel save(Channel channel) {
        logger.info("channel {} created", channel.getName());
        return channelRepository.save(channel);
    }

    @PreAuthorize("hasAuthority('CHANNEL_EDITOR')")
    void delete(Channel channel) {
        channelRepository.delete(channel);
    }

    boolean exists(int id){
        return channelRepository.existsById(id);
    }

    Collection<Message> getAllMessagesFromChannel(int id) {
        Channel channel = channelRepository.findById(id).orElse(null);
        if(channel!=null){
            logger.info("message is size {}", channel.getMessages().size());
            return channel.getMessages();
        }
        return null;
    }
}
