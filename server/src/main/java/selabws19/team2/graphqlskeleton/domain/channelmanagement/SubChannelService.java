package selabws19.team2.graphqlskeleton.domain.channelmanagement;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import selabws19.team2.graphqlskeleton.infrastructure.model.SubChannel;
import selabws19.team2.graphqlskeleton.infrastructure.repository.SubChannelRepository;

import java.io.Serializable;
import java.util.Set;

/**
 * Service for accessing and manipulating channel data.
 *
 * @author Neuhuber Oskar
 */
@Service
public class SubChannelService implements Serializable {
    private final SubChannelRepository channelRepository;

    private Logger logger = LoggerFactory.getLogger(SubChannelService.class);

    public SubChannelService(SubChannelRepository channelRepository) {
        this.channelRepository = channelRepository;
    }

    SubChannel load(int channelId, String name) {
        return channelRepository.findFirstByChannelIdAndName(channelId, name);
    }

    SubChannel load(int id) {
        return channelRepository.findById(id).orElse(null);
    }

    Set<SubChannel> getAll(int channelId) {
        return channelRepository.findAllByChannelId(channelId);
    }

    @PreAuthorize("hasAuthority('CHANNEL_EDITOR')")
    SubChannel save(SubChannel channel) {
        logger.info("channel {} created", channel.getName());
        return channelRepository.save(channel);
    }

    @PreAuthorize("hasAuthority('CHANNEL_EDITOR')")
    void delete(SubChannel channel) {
        channelRepository.delete(channel);
    }

    boolean exists(int id) {
        return channelRepository.existsById(id);
    }

    boolean exists(int channelId, String name) {
        return channelRepository.existsByChannelIdAndName(channelId, name);
    }
}
