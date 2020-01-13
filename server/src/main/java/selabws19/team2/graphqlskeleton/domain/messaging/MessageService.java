package selabws19.team2.graphqlskeleton.domain.messaging;

import io.reactivex.Flowable;
import org.reactivestreams.Publisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import selabws19.team2.graphqlskeleton.domain.log.LogEvent;
import selabws19.team2.graphqlskeleton.domain.log.LogService;
import selabws19.team2.graphqlskeleton.domain.messaging.DTO.MessageDTO;

import java.io.Serializable;
import java.util.Collection;
import java.util.Date;
import java.util.Optional;
import java.util.Set;

@Service
public class MessageService implements Serializable {

    private Logger logger = LoggerFactory.getLogger(MessageService.class);

    private final MessageRepository messageRepository;
    private final ChannelRepository channelRepository;
    private final MessageFactory messageFactory;
    private final LogService logService;

    public MessageService(MessageRepository messageRepository, ChannelRepository channelRepository, MessageFactory messageFactory,
                          LogService logService) {
        this.messageRepository = messageRepository;
        this.channelRepository = channelRepository;
        this.messageFactory = messageFactory;
        this.logService = logService;
    }

    Collection<Message> getAllMessages() {
        return messageRepository.findAll();
    }

    @PreAuthorize("hasAuthority('ADMIN') or #message.creator.username eq authentication.name")
    Message save(Message message) {
        Message save = messageRepository.save(message);
        MessageListener.onMessageSend(message);
        logger.info("message " + message.getText() + " saved");
        return save;
    }

    @PreAuthorize("hasAuthority('ADMIN') or #message.creator.username eq authentication.name")
    void delete(Message message) {
        logger.info("message" + message.getText() + "deleted");
        logService.log(AuthUtil.currentUser().getUsername(), LogEvent.MESSAGE_DELETE, "deleted message "+message.getId());
        messageRepository.delete(message);
    }

    public MessageDTO createMessage(MessageDTO message, int channel_id) {
        MessagingUser creator = AuthUtil.currentUser();

        Message newMessage = new Message();
        newMessage.setText(message.getText());
        newMessage.setTimestamp(new Date());
        newMessage.setCreator(creator);

        Channel channel = channelRepository.findById(channel_id).orElse(null);

        if(channel== null || channel.getIsBlocked()){
            logger.info("tried to write into a blocked channel!");
            return null;
        }
        Set<Message> messagesOfChannel = channel.getMessages();
        messagesOfChannel.add(newMessage);
        channel.setMessages(messagesOfChannel);

        try {
            Message savedMessage = save(newMessage);
            logger.info("Created message '{}' ", savedMessage.getText());
            Channel savedChannel = channelRepository.save(channel);
            MessageListener.onMessageSend(savedMessage);
            logger.info("Created message '{}' in channel '{}'", savedMessage.getText(), savedChannel.getName());
            return messageFactory.createDTO(savedMessage);
        } catch (AccessDeniedException e) {
            logger.info("'{}' tried to create message '{}' with insufficient rights", creator.getUsername(), message.getText());
            return null;
        }
    }

    public Publisher<Collection<MessageDTO>> getLiveMessages(int channel_id) {
        Optional<Channel> channel = channelRepository.findById(channel_id);
        if (!channel.isPresent()) {
            return null;
        }

        logger.info(channel.get().getName() + " subscribed to messages");
        Flowable<Message> publisher = MessageListener.getPublisher();
        //publisher.doOnEach(System.out::println).subscribe();
        return publisher
                .map(message -> getAllMessagesFromChannel(channel_id));
    }

    public Collection<MessageDTO> getAllMessagesFromChannel(int id) {
        Channel channel = channelRepository.findById(id).orElse(null);
        if (channel != null) {
            logger.info("message is size {}", channel.getMessages().size());
            return messageFactory.createDTOSet(channel.getMessages());
        }
        return null;
    }
}
