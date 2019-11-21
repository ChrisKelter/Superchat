package selabws19.team2.graphqlskeleton.data.message;

import com.coxautodev.graphql.tools.GraphQLMutationResolver;
import com.coxautodev.graphql.tools.GraphQLQueryResolver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.data.channel.Channel;
import selabws19.team2.graphqlskeleton.data.channel.ChannelService;
import selabws19.team2.graphqlskeleton.data.user.User;
import selabws19.team2.graphqlskeleton.data.user.UserService;

import java.util.Collection;
import java.util.Date;
import java.util.Set;

@Component
public class MessageResolver implements GraphQLQueryResolver, GraphQLMutationResolver {

    private final MessageService messageService;
    private final ChannelService channelService;
    private final UserService userService;

    private final Logger logger = LoggerFactory.getLogger(MessageResolver.class);

    public MessageResolver(MessageService messageService, ChannelService channelService, UserService userService) {
        this.messageService = messageService;
        this.channelService = channelService;
        this.userService = userService;
    }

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
            Channel savedChannel = channelService.save(channel);
            logger.info("Created message '{}' in channel '{}'", savedMessage.getText(), savedChannel.getName());
            return savedMessage;
        }catch (AccessDeniedException e){
            logger.info("'{}' tried to create message '{}' with insufficient rights", creator.getUsername(), message.getText());
            return null;
        }
    }
}
