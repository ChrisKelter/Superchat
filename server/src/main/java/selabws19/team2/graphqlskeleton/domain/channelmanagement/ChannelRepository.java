package selabws19.team2.graphqlskeleton.domain.channelmanagement;

import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import selabws19.team2.graphqlskeleton.application.model.ChannelDTO;
import selabws19.team2.graphqlskeleton.domain.ModelFactory;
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
    private final ModelFactory modelFactory;

    public ChannelRepository(UserJpaRepository userJpaRepository, ModelFactory modelFactory, ChannelJpaRepository channelJpaRepository) {
        this.userJpaRepository = userJpaRepository;
        this.modelFactory = modelFactory;
        this.channelJpaRepository = channelJpaRepository;
    }

    public ChannelDomain findFirstByName(String name) {
        Channel firstByName = channelJpaRepository.findFirstByName(name);
        return modelFactory.create(firstByName, ChannelDomain.class);
    }

    public boolean existsByName(String name) {
        return channelJpaRepository.existsByName(name);
    }

    public Set<ChannelDomain> findInvitationsByUser(ChannelUser user) {
        User jpaUser = userJpaRepository.findFirstByUsername(user.username);
        Set<Channel> invitedChannels = channelJpaRepository.findInvitationsByInvitedContains(jpaUser);
        return invitedChannels.stream().map(this::toDomain).collect(Collectors.toSet());
    }

    public Optional<ChannelDomain> findById(int id) {
        Optional<Channel> optionalChannel = channelJpaRepository.findById(id);
        return optionalChannel.map(this::toDomain);
    }

    public ChannelDomain save(ChannelDomain channel) {
        Channel c = toJPA(channel);
        return toDomain(channelJpaRepository.save(c));
    }

    public void delete(ChannelDomain channel) {
        Channel toDelete = toJPA(channel);
        channelJpaRepository.delete(toDelete);
    }

    public List<ChannelDomain> findAll() {
        return channelJpaRepository.findAll().stream().map(this::toDomain).collect(Collectors.toList());
    }

    public boolean existsById(int id) {
        return channelJpaRepository.existsById(id);
    }


    private ChannelDomain toDomain(Channel channel) {
        return modelFactory.create(channel, ChannelDomain.class);
    }

    private Channel toJPA(ChannelDomain channel) {
        return modelFactory.create(channel, Channel.class);
    }
}
