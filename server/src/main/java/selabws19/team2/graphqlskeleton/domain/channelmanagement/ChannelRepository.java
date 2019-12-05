package selabws19.team2.graphqlskeleton.domain.channelmanagement;

import org.springframework.stereotype.Repository;
import selabws19.team2.graphqlskeleton.infrastructure.model.Channel;
import selabws19.team2.graphqlskeleton.infrastructure.model.User;
import selabws19.team2.graphqlskeleton.infrastructure.repository.ChannelJpaRepository;
import selabws19.team2.graphqlskeleton.infrastructure.repository.UserJpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
public class ChannelRepository {

    private final ChannelJpaRepository channelJpaRepository;
    private final UserJpaRepository userJpaRepository;
    private final ChannelFactory channelFactory;

    public ChannelRepository(ChannelJpaRepository channelJpaRepository, UserJpaRepository userJpaRepository, ChannelFactory channelFactory) {
        this.channelJpaRepository = channelJpaRepository;
        this.userJpaRepository = userJpaRepository;
        this.channelFactory = channelFactory;
    }

    public ManagedChannel findFirstByName(String name) {
        Channel firstByName = channelJpaRepository.findFirstByName(name);
        return channelFactory.createManagedChannel(firstByName);
    }

    public boolean existsByName(String name) {
        return channelJpaRepository.existsByName(name);
    }

    public Set<ManagedChannel> findInvitationsByUser(ChannelUser user) {
        User jpaUser = userJpaRepository.findFirstByUsername(user.getUsername());
        Set<Channel> invitedChannels = channelJpaRepository.findInvitationsByInvitedContains(jpaUser);
        return invitedChannels.stream().map(channelFactory::createManagedChannel).collect(Collectors.toSet());
    }

    public Optional<ManagedChannel> findById(int id) {
        Optional<Channel> optionalChannel = channelJpaRepository.findById(id);
        return optionalChannel.map(channelFactory::createManagedChannel);
    }

    public ManagedChannel save(ManagedChannel channel) {
        Channel c = channelFactory.createChannel(channel);
        return channelFactory.createManagedChannel(channelJpaRepository.save(c));
    }

    public void delete(ManagedChannel channel) {
        Channel toDelete = channelFactory.createChannel(channel);
        channelJpaRepository.delete(toDelete);
    }

    public List<ManagedChannel> findAll() {
        return channelJpaRepository.findAll().stream().map(channelFactory::createManagedChannel).collect(Collectors.toList());
    }

    public boolean existsById(int id) {
        return channelJpaRepository.existsById(id);
    }

}
