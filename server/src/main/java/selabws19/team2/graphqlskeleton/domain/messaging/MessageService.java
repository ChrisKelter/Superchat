package selabws19.team2.graphqlskeleton.domain.messaging;

import io.reactivex.Flowable;
import org.jetbrains.annotations.NotNull;
import org.reactivestreams.Publisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import selabws19.team2.graphqlskeleton.domain.messaging.DTO.MessageDTO;
import selabws19.team2.graphqlskeleton.domain.messaging.DTO.TagDTO;
import javax.servlet.http.Part;
import selabws19.team2.graphqlskeleton.domain.storage.StorageService;
import java.io.IOException;
import java.io.Serializable;
import java.util.*;

@Service
public class MessageService implements Serializable {

    private Logger logger = LoggerFactory.getLogger(MessageService.class);

    private final MessageRepository messageRepository;
    private final ChannelRepository channelRepository;
    private final TagRepository tagRepository;
    private final MessageFactory messageFactory;
    private final StorageService storageService;

    public MessageService(MessageRepository messageRepository, ChannelRepository channelRepository, MessageFactory messageFactory, TagRepository tagRepository, StorageService storageService) {
        this.messageRepository = messageRepository;
        this.channelRepository = channelRepository;
        this.messageFactory = messageFactory;
        this.tagRepository= tagRepository;
        this.storageService = storageService;
    }

    @PreAuthorize("hasAuthority('USER')")
    boolean delete(int id) {
        Optional<Message> optional = messageRepository.findById(id);
        MessagingUser currentUser = AuthUtil.currentUser();

        if (!optional.isPresent()) {
            logger.info("'{}' tried to delete message with id '{}' that doesn't exist", currentUser.getUsername(), id);
            return false;
        }
        Message toDelete = optional.get();
        if (!toDelete.isCreator(currentUser)) {
            logger.info("'{}' tried to delete message with id '{}' but is not creator of message", currentUser.getUsername(), id);
            return false;
        }
        try {
            messageRepository.delete(toDelete);
            logger.info("Message '{}' was deleted by '{}'", id, currentUser.getUsername());
            return true;
        } catch (AccessDeniedException e) {
            logger.info("'{}' tried to delete message with insufficient rights '{}'", currentUser.getUsername(), id);
            return false;
        }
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
        messageRepository.delete(message);
    }

    @PreAuthorize("hasAuthority('USER')")
    public MessageDTO createMessage(MessageDTO message, int channel_id, Part attachment) {

        MessagingUser creator = AuthUtil.currentUser();
        Channel channel = channelRepository.findById(channel_id).orElse(null);

        // if the current user is no member or moderator of the channel
        if(!(channel.isMember(creator) || channel.isModerator(creator))){
            return null;
        }

        Message newMessage = new Message();
        newMessage.setText(message.getText());
        newMessage.setTimestamp(new Date());
        newMessage.setCreator(creator);

        // save avatar if uploaded
        if(attachment != null) {
            try {
                String fileName = storageService.store(attachment);
                newMessage.setAttachment(fileName);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        //Tags part
        Set<Tag> setOfTags = newMessage.getTags();

        if(channel== null || channel.getIsBlocked()){
            logger.info("tried to write into a blocked channel!");
            return null;
        }
        for(TagDTO tag: message.getTags()){
            Tag newTag = new Tag();
            newTag.setName(tag.getName());

            //TODO check if tag already exist
            Tag tagExists = tagRepository.findByName(tag.getName());
            if(tagExists == null){
                Tag savedTag = tagRepository.save(newTag);
                setOfTags.add(savedTag);
            }else{
                setOfTags.add(tagExists);
            }
        }

        newMessage.setTags(setOfTags);

        Set<Message> messagesOfChannel = channel.getMessages();
        messagesOfChannel.add(newMessage);
        channel.setMessages(messagesOfChannel);

        try {
            Message savedMessage = messageRepository.save(newMessage);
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
            return messageFactory.createDTOSet(channel.getMessages());
        }
        return null;
    }

    public Tag getTag(String name) { return tagRepository.findByName(name); }


    //TODO: add preauthorized
    public MessageDTO update(MessageDTO updated) {

        MessagingUser currentUser = AuthUtil.currentUser();
        Optional<Message> originalOptional = messageRepository.findById(updated.getId());
        try {
            Message original = originalOptional.get();
            if(updated.getText() != null && !updated.getText().isEmpty()){
                original.setText(updated.getText());
            }
            Message saved = messageRepository.save(original);
            logger.info("Message '{}' updated by '{}'", saved.getId(), currentUser.getUsername());
            return messageFactory.createDTO(saved);
        } catch (AccessDeniedException e) {
            logger.info("'{}' tried to update message '{}' with insufficient rights", currentUser.getUsername(), updated.getId());
            return null;
        }
    }
}
