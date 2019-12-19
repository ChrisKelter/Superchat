package selabws19.team2.graphqlskeleton.domain.messaging;

import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.domain.ModelFactory;
import selabws19.team2.graphqlskeleton.domain.messaging.DTO.MessageDTO;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Factory to transform Messages from Domain to Application Objects
 *
 * @author Oskar Neuhuber
 */
@Component
class MessageFactory extends ModelFactory {

    private final UserFactory userFactory;

    public MessageFactory(UserFactory userFactory) {
        this.userFactory = userFactory;
    }

    public Set<MessageDTO> createDTOSet(Collection<Message> message) {
        return message.stream().map(this::createDTO).collect(Collectors.toSet());
    }

    public MessageDTO createDTO(Message message) {
        MessageDTO dto = create(message, MessageDTO.class);
        dto.setCreator(userFactory.createDTO(message.getCreator()));
        return dto;
    }
}
