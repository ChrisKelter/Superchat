package selabws19.team2.graphqlskeleton.domain.messaging;

import io.reactivex.Flowable;
import org.reactivestreams.Publisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import selabws19.team2.graphqlskeleton.domain.log.LogEvent;
import selabws19.team2.graphqlskeleton.domain.log.LogService;
import selabws19.team2.graphqlskeleton.domain.messaging.DTO.MessageDTO;
import selabws19.team2.graphqlskeleton.domain.messaging.DTO.TagDTO;
import selabws19.team2.graphqlskeleton.domain.storage.StorageService;
import selabws19.team2.graphqlskeleton.domain.user.UserDTO;

import javax.servlet.http.Part;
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
    private final LogService logService;

    public MessageService(MessageRepository messageRepository, ChannelRepository channelRepository, MessageFactory messageFactory, TagRepository tagRepository, StorageService storageService, LogService logService) {
        this.messageRepository = messageRepository;
        this.channelRepository = channelRepository;
        this.messageFactory = messageFactory;
        this.tagRepository= tagRepository;
        this.storageService = storageService;
        this.logService = logService;
    }

    @PreAuthorize("isAuthenticated()")
    public boolean delete(int id) {
        MessagingUser currentUser = AuthUtil.currentUser();
        Optional<Message> originalOptional = messageRepository.findById(id);

        if(!originalOptional.isPresent()){
            logger.info("'{}' tried to delete already deleted message with id '{}'", currentUser.getUsername(), id);
            return false;
        }
        Message toDelete = originalOptional.get();
        if (!(toDelete.isCreator(currentUser))) {
            logger.info("'{}' tried to delete message with id '{}' but is not creator of message", currentUser.getUsername(), id);
            return false;
        }

        Channel channel = channelRepository.findById(toDelete.getChannel().getId()).orElse(null);

        // if the current user is no member or moderator of the channel
        if(channel==null || channel.getIsBlocked()){
            logger.info("'{}' tried to delete message with id '{}' in blocked or deleted channel {} ", currentUser.getUsername(), id, toDelete.getChannel().id);
            return false;
        }

        try{
            messageRepository.delete(toDelete);
            MessageListener.onMessageSend(toDelete);
            logger.info("Message '{}'deleted by '{}'", id, currentUser.getUsername());
            logService.log(AuthUtil.currentUser().getUsername(), LogEvent.MESSAGE_DELETE, "deleted message "+id);
            return true;
        } catch (AccessDeniedException e) {
            logger.info("'{}' tried to delete Message '{}' with insufficient rights", currentUser.getUsername(), id);
            return false;
        }

    }


    @PreAuthorize("isAuthenticated()")
    public MessageDTO createMessage(MessageDTO message, int channel_id, Part attachment) {

        MessagingUser creator = AuthUtil.currentUser();
        Channel channel = channelRepository.findById(channel_id).orElse(null);

        // if the current user is no member or moderator of the channel
        if(channel==null || !(channel.isMember(creator) || channel.isModerator(creator) || channel.getIsBlocked())){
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
        if (message.getTags()!= null) {
            for (TagDTO tag : message.getTags()) {
                Tag newTag = new Tag();
                newTag.setName(tag.getName());

                //TODO check if tag already exist
                Tag tagExists = tagRepository.findByName(tag.getName());
                if (tagExists == null) {
                    Tag savedTag = tagRepository.save(newTag);
                    setOfTags.add(savedTag);
                } else {
                    setOfTags.add(tagExists);
                }
            }
        }

        newMessage.setTags(setOfTags);
        newMessage.setChannel(channel);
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
        MessagingUser user = AuthUtil.currentUser();
        Channel channel = channelRepository.findById(id).orElse(null);
        if (channel != null) {
            Set<Message> messages = channel.getMessages();
            Set<Message> savedMessages = new HashSet<>();
            for(Message m : messages){
                Set<MessagingUser> userSet = m.getInformedUsers();
                if(!(userSet.contains(user))){
                    userSet.add(user);
                    m.setInformedUsers(userSet);
                }
                Message saved = messageRepository.save(m);
                savedMessages.add(saved);
            }
            return messageFactory.createDTOSet(savedMessages);
        }
        return null;
    }

    public Tag getTag(String name) { return tagRepository.findByName(name); }


    @PreAuthorize("isAuthenticated()")
    public MessageDTO update(MessageDTO updated) {

        MessagingUser currentUser = AuthUtil.currentUser();

        try {

            Optional<Message> originalOptional = messageRepository.findById(updated.getId());
            if(!originalOptional.isPresent()){
                logger.error("'{}' tried to update deleted message with id '{}'", currentUser, updated.getId());
                return null;
            }
            Message original = originalOptional.get();
            Optional<Channel> channel = channelRepository.findById(original.getChannel().getId());
            if(!channel.isPresent() || channel.get().getIsBlocked()){
                logger.error("'{}' tried to update message with id '{}' in blocked or deleted channel {}", currentUser, updated.getId(), updated.getChannel().getId());
            }

            if (!(original.isCreator(currentUser))) {
                logger.info("'{}' tried to update message with id '{}' but is not creator of message", currentUser.getUsername(), original.getId());
                return null;
            }
            if(updated.getText() != null && !updated.getText().isEmpty()){
                original.setText(updated.getText());
            }
            Message saved = messageRepository.save(original);
            MessageListener.onMessageSend(saved);
            logger.info("Message '{}' updated by '{}'", saved.getId(), currentUser.getUsername());
            return messageFactory.createDTO(saved);
        } catch (AccessDeniedException e) {
            logger.info("'{}' tried to update message '{}' with insufficient rights", currentUser.getUsername(), updated.getId());
            return null;
        }
    }

    public Set<MessageDTO> getAllUnreadMessagesFromUser(UserDTO user){

        logger.info("in service userid {}", user.getUsername());

        List<Channel> channelList= channelRepository.findAll();
        Set<Message> unreadMessages = new HashSet<>();
        MessagingUser messagingUser = new MessagingUser();
        Set<Message> messagesByUser= new HashSet<>();
        messagingUser.setUsername(user.getUsername());

        logger.info("messaging user {}", messagingUser.getUsername());

        for(Channel c: channelList) {
            logger.info("for Channel id {}", c.getId());
            messagesByUser=messageRepository.findAllByCreatorIsNotAndChannel(messagingUser,c);
            for(Message m: messagesByUser){
                if(!(m.getInformedUsers().contains(messagingUser) &&(!m.isDeleted()))){
                    logger.info("for Message text {}", m.getText());
                    unreadMessages.add(m);
                }
            }
        }

        return messageFactory.createDTOSet(unreadMessages);
    }
}
