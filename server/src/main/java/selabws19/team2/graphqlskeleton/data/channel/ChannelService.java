package selabws19.team2.graphqlskeleton.data.channel;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import selabws19.team2.graphqlskeleton.data.message.Message;
import selabws19.team2.graphqlskeleton.data.user.User;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.Set;

/**
 * Service for accessing and manipulating Channel data.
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

    List<Channel> getAll() {
        return channelRepository.findAll();
    }

    public Channel save(Channel channel) {
        Channel save = channelRepository.save(channel);
        ChannelListener.onChannelChange(save);
        return save;
    }

    @PreAuthorize("hasAuthority('CHANNEL_EDITOR')")
    void delete(Channel channel) {
        channelRepository.delete(channel);
    }

    boolean exists(int id){
        return channelRepository.existsById(id);
    }

    public Collection<Message> getAllMessagesFromChannel(int id) {
        Channel channel = channelRepository.findById(id).orElse(null);
        if(channel!=null){
            logger.info("message is size {}", channel.getMessages().size());
            return channel.getMessages();
        }
        return null;
    }
    boolean exists(String name){
        return channelRepository.existsByName(name);
    }

    Set<Channel> findInvitationsOfUser(User user) {
        return channelRepository.findInvitationsByInvitedContains(user);
    }

}
