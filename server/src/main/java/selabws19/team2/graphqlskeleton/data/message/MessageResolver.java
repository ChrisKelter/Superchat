package selabws19.team2.graphqlskeleton.data.message;

import com.coxautodev.graphql.tools.GraphQLMutationResolver;
import com.coxautodev.graphql.tools.GraphQLQueryResolver;
import com.coxautodev.graphql.tools.GraphQLSubscriptionResolver;
import io.reactivex.Flowable;
import org.reactivestreams.Publisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.data.channel.Channel;
import selabws19.team2.graphqlskeleton.data.channel.ChannelListener;
import selabws19.team2.graphqlskeleton.data.channel.ChannelService;
import selabws19.team2.graphqlskeleton.data.user.User;
import selabws19.team2.graphqlskeleton.data.user.UserService;

import java.util.Collection;
import java.util.Date;
import java.util.Set;

@Component
public class MessageResolver implements GraphQLQueryResolver, GraphQLMutationResolver, GraphQLSubscriptionResolver {

    private final MessageService messageService;
    private final ChannelService channelService;
    private final UserService userService;

    private final Logger logger = LoggerFactory.getLogger(MessageResolver.class);

    public MessageResolver(MessageService messageService, ChannelService channelService, UserService userService) {
        this.messageService = messageService;
        this.channelService = channelService;
        this.userService = userService;
    }

    /**
     *  Method for creating a new Message
     * @param message
     * @param channel_id
     * @return
     */
    public Message createMessage(Message message, int channel_id) {
        User creator = userService.loadAuthenticated();

        Message newMessage = new Message();
        newMessage.setText(message.getText());
        newMessage.setTimestamp(new Date());
        newMessage.setCreator(creator);

        Channel channel = this.channelService.load(channel_id);
        Set<Message> messagesOfChannel = channel.getMessages();
        messagesOfChannel.add(newMessage);
        channel.setMessages(messagesOfChannel);

        try{
            Message savedMessage = messageService.save(newMessage);
            logger.info("Created message '{}' ", savedMessage.getText());
            Channel savedChannel = channelService.save(channel);
            MessageListener.onMessageSend(message);
            logger.info("Created message '{}' in channel '{}'", savedMessage.getText(), savedChannel.getName());
            return savedMessage;
        }catch (AccessDeniedException e){
            logger.info("'{}' tried to create message '{}' with insufficient rights", creator.getUsername(), message.getText());
            return null;
        }
    }

    /**
     * Method for subscription to channel
     * @param channel_id
     * @return
     */
    public Publisher<Collection<Message>> messages(int channel_id) {
        Channel channel = channelService.load(channel_id);
        if (channel == null) {
            return null;
        }

        logger.info(channel.getName() + " subscribed to messages");
        Flowable<Message> publisher = MessageListener.getPublisher();
        //publisher.doOnEach(System.out::println).subscribe();
        return publisher
                .map(message -> channelService.getAllMessagesFromChannel(channel_id));
    }
}
