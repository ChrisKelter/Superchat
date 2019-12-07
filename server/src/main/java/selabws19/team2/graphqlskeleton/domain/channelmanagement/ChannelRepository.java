package selabws19.team2.graphqlskeleton.domain.channelmanagement;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import selabws19.team2.graphqlskeleton.infrastructure.model.Channel;
import selabws19.team2.graphqlskeleton.infrastructure.model.SubChannel;
import selabws19.team2.graphqlskeleton.infrastructure.model.User;
import selabws19.team2.graphqlskeleton.infrastructure.repository.ChannelJpaRepository;
import selabws19.team2.graphqlskeleton.infrastructure.repository.SubChannelJpaRepository;
import selabws19.team2.graphqlskeleton.infrastructure.repository.UserJpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
class ChannelRepository {

    private final ChannelJpaRepository channelJpaRepository;
    private final SubChannelJpaRepository subChannelJpaRepository;
    private final UserJpaRepository userJpaRepository;
    private final Factory factory;

    public ChannelRepository(UserJpaRepository userJpaRepository, ChannelJpaRepository channelJpaRepository, Factory factory, SubChannelJpaRepository subChannelJpaRepository) {
        this.userJpaRepository = userJpaRepository;
        this.channelJpaRepository = channelJpaRepository;
        this.factory = factory;
        this.subChannelJpaRepository = subChannelJpaRepository;
    }

    public ChannelDomain findFirstByName(String name) {
        Channel firstByName = channelJpaRepository.findFirstByName(name);
        return factory.toDomain(firstByName);
    }

    public boolean existsByName(String name) {
        return channelJpaRepository.existsByName(name);
    }

    public Set<ChannelDomain> findInvitationsByUser(ChannelUser user) {
        User jpaUser = userJpaRepository.findFirstByUsername(user.getUsername());
        Set<Channel> invitedChannels = channelJpaRepository.findInvitationsByInvitedContains(jpaUser);
        return factory.toChannelDomainSet(invitedChannels);
    }

    public Optional<ChannelDomain> findById(int id) {
        Optional<Channel> optionalChannel = channelJpaRepository.findById(id);
        return optionalChannel.map(factory::toDomain);
    }

    public ChannelDomain save(ChannelDomain channel) {
        Channel c = factory.toJPA(channel);
        return factory.toDomain(channelJpaRepository.save(c));
    }

    public void delete(ChannelDomain channel) {
        Channel toDelete = factory.toJPA(channel);
        channelJpaRepository.delete(toDelete);
    }

    public List<ChannelDomain> findAll() {
        return factory.toChannelDomainList(channelJpaRepository.findAll());
    }

    public SubChannelDomain save(SubChannelDomain subChannel) {
        SubChannel toSave = factory.toJPA(subChannel);
        SubChannel save = subChannelJpaRepository.save(toSave);
        return factory.toDomain(save);
    }
}
