package selabws19.team2.graphqlskeleton.data.message;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import java.io.Serializable;

import java.util.Collection;

@Service
public class MessageService implements Serializable {

    @Autowired
    private MessageRepository messageRepository;

    private Logger logger = LoggerFactory.getLogger(MessageService.class);

    Collection<Message> getAllMessages(){
        return messageRepository.findAll();
    }

    @PreAuthorize("hasAuthority('ADMIN') or #user.username eq authentication.name")
    Message save(Message message){
        Message save = messageRepository.save(message);
        MessageListener.onMessageSend(message);
        logger.info("message " + message.getText() + " saved");
        return save;
    }

    @PreAuthorize("hasAuthority('ADMIN') or #user.username eq authentication.name")
    void delete(Message message){
        logger.info("message" + message.getText() + "deleted");
        messageRepository.delete(message);
    }

}
