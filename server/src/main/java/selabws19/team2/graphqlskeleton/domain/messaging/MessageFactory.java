package selabws19.team2.graphqlskeleton.domain.messaging;

import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.domain.ModelFactory;
import selabws19.team2.graphqlskeleton.domain.messaging.DTO.MessageDTO;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Component
class MessageFactory extends ModelFactory {

    private final UserFactory userFactory;

    public MessageFactory(UserFactory userFactory) {
        this.userFactory = userFactory;
    }

    public List<MessageDTO> createDTOList(Collection<Message> message) {
        return message.stream().map(this::createDTO).collect(Collectors.toList());
    }

    public MessageDTO createDTO(Message message) {
        MessageDTO dto = create(message, MessageDTO.class);
        dto.setCreator(userFactory.createDTO(message.getCreator()));
        return dto;
    }
}
