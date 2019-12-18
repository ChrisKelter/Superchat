package selabws19.team2.graphqlskeleton.domain.messaging;

import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.domain.ModelFactory;
import selabws19.team2.graphqlskeleton.domain.messaging.DTO.SubChannelDTO;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Factory to transform SubChannels from Domain to Application Objects
 *
 * @author Oskar Neuhuber
 */
@Component
class SubChannelFactory extends ModelFactory {
    public SubChannelDTO createDTO(SubChannel subChannel) {
        return create(subChannel, SubChannelDTO.class);
    }

    public Set<SubChannelDTO> createDTOSet(Collection<SubChannel> subChannels) {
        return subChannels.stream().map(this::createDTO).collect(Collectors.toSet());
    }
}
