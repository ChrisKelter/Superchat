package selabws19.team2.graphqlskeleton.application.resolver;

import com.coxautodev.graphql.tools.GraphQLMutationResolver;
import com.coxautodev.graphql.tools.GraphQLQueryResolver;
import com.coxautodev.graphql.tools.GraphQLSubscriptionResolver;
import graphql.schema.DataFetchingEnvironment;
import org.reactivestreams.Publisher;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.domain.messaging.DTO.MessageDTO;
import selabws19.team2.graphqlskeleton.domain.messaging.MessageService;
import selabws19.team2.graphqlskeleton.domain.user.UserDTO;

import javax.servlet.http.Part;
import java.util.Collection;
import java.util.Set;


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
    public MessageDTO createMessage(MessageDTO message, int channel_id, Part tmp, DataFetchingEnvironment env) {
        Part attachment = env.getArgument("attachment");
        return messageService.createMessage(message,channel_id, attachment);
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

    public Set<MessageDTO> getAllUnreadMessagesFromUser(UserDTO user){
        return messageService.getAllUnreadMessagesFromUser(user);
    }
}
