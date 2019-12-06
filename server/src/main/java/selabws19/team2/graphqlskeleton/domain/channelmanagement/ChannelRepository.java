package selabws19.team2.graphqlskeleton.domain.channelmanagement;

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

    ChannelDTO toDTO(ChannelDomain channelDomain){
        return modelFactory.create(channelDomain, ChannelDTO.class);
    }

    private final ChannelJpaRepository channelJpaRepository;
    private final UserJpaRepository userJpaRepository;
    private final ModelFactory modelFactory;

    public ChannelRepository(ChannelJpaRepository channelJpaRepository, UserJpaRepository userJpaRepository, ModelFactory modelFactory) {
        this.channelJpaRepository = channelJpaRepository;
        this.userJpaRepository = userJpaRepository;
        this.modelFactory = modelFactory;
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
        return toinvitedChannels.stream().map(modelFactory::createChannelDTO).collect(Collectors.toSet());
    }

    public Optional<ChannelDomain> findById(int id) {
        Optional<Channel> optionalChannel = channelJpaRepository.findById(id);
        return optionalChannel.map(modelFactory::createChannelDTO);
    }

    public ChannelDomain save(ChannelDomain channel) {
        Channel c = modelFactory.createChannel(channel);
        return modelFactory.createChannelDTO(channelJpaRepository.save(c));
    }

    public void delete(ChannelDomain channel) {
        Channel toDelete = modelFactory.createChannel(channel);
        channelJpaRepository.delete(toDelete);
    }

    public List<ChannelDomain> findAll() {
        return channelJpaRepository.findAll().stream().map(modelFactory::createChannelDTO).collect(Collectors.toList());
    }

    public boolean existsById(int id) {
        return channelJpaRepository.existsById(id);
    }

}
