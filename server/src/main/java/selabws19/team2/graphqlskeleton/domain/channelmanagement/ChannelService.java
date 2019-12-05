package selabws19.team2.graphqlskeleton.domain.channelmanagement;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.io.Serializable;
import java.util.List;
import java.util.Set;


@Service
public class ChannelService implements Serializable {
    private final ChannelRepository channelRepository;

    public ChannelService(ChannelRepository channelRepository) {
        this.channelRepository = channelRepository;
    }

    ManagedChannel load(String name) {
        return channelRepository.findFirstByName(name);
    }

    ManagedChannel load(int id){
        return channelRepository.findById(id).orElse(null);
    }

    List<ManagedChannel> getAll() {
        return channelRepository.findAll();
    }

    ManagedChannel save(ManagedChannel channel) {
        return channelRepository.save(channel);
    }

    @PreAuthorize("hasAuthority('CHANNEL_EDITOR')")
    void delete(ManagedChannel channel) {
        channelRepository.delete(channel);
    }

    boolean exists(int id){
        return channelRepository.existsById(id);
    }
    boolean exists(String name){
        return channelRepository.existsByName(name);
    }

    Set<ManagedChannel> findInvitationsOfUser(ChannelUser user) {
        return channelRepository.findInvitationsByUser(user);
    }

}
