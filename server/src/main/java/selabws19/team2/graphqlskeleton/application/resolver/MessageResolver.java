package selabws19.team2.graphqlskeleton.application.resolver;

import com.coxautodev.graphql.tools.GraphQLMutationResolver;
import com.coxautodev.graphql.tools.GraphQLQueryResolver;
import com.coxautodev.graphql.tools.GraphQLSubscriptionResolver;
import org.reactivestreams.Publisher;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.domain.messaging.DTO.MessageDTO;
import selabws19.team2.graphqlskeleton.domain.messaging.MessageService;

import java.util.Collection;


@Component
public class MessageResolver implements GraphQLQueryResolver, GraphQLMutationResolver, GraphQLSubscriptionResolver {

    private final MessageService messageService;

    public MessageResolver(MessageService messageService) {
        this.messageService = messageService;
    }

    /**
     *  Method for creating a new Message
     * @param message
     * @param channel_id
     * @return
     */
    public MessageDTO createMessage(MessageDTO message, int channel_id) {
        return messageService.createMessage(message,channel_id);
    }

    /**
     * Method for subscription to channel
     * @param channel_id
     * @return
     */
    public Publisher<Collection<MessageDTO>> messages(int channel_id) {
        return messageService.getLiveMessages(channel_id);
    }

    public Collection<MessageDTO> allMessagesFromChannel(int channel_id){
        return messageService.getAllMessagesFromChannel(channel_id);
    }

    public MessageDTO updateMessage(MessageDTO message) {
        return messageService.update(message);
    }

    public boolean deleteMessage(int id){
        return messageService.delete(id);
    }
}
