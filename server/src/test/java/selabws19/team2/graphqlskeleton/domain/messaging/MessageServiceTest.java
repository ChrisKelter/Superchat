package selabws19.team2.graphqlskeleton.domain.messaging;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.Before;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit4.SpringRunner;
import selabws19.team2.graphqlskeleton.domain.messaging.DTO.ChannelDTO;
import selabws19.team2.graphqlskeleton.domain.messaging.DTO.MessageDTO;
import selabws19.team2.graphqlskeleton.domain.messaging.DTO.TagDTO;
import selabws19.team2.graphqlskeleton.domain.user.UserDTO;
import selabws19.team2.graphqlskeleton.domain.user.UserService;

import java.util.HashSet;
import java.util.Set;

@RunWith(SpringRunner.class)
@DirtiesContext
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class MessageServiceTest {

    @Autowired
    private ChannelService channelService;

    @Autowired
    private UserService userService;

    @Autowired
    private MessageService messageService;

    public ChannelDTO testChannel;

    @BeforeEach
    public void init(){
        ChannelDTO newChannel= new ChannelDTO();
        newChannel.setName("TestChannel");
        newChannel.setIsBlocked(false);
        this.testChannel = channelService.create(newChannel);
    }

    @Test
    @WithMockUser(username = "user1", authorities = {"CHANNEL_EDITOR"})
    void createSimpleMessage() {
        MessageDTO newMessage = new MessageDTO();
        newMessage.setText("Test");
        System.out.println(this.testChannel.getId());

        MessageDTO saved= messageService.createMessage(newMessage,this.testChannel.getId(),null);
        assertNotNull(saved);
        assertEquals(newMessage.getText(),saved.getText());
    }

    @Test
    @WithMockUser(username = "user1", authorities = {"CHANNEL_EDITOR"})
    void createMessage(){
        TagDTO tagDTO= new TagDTO();
        tagDTO.setName("#testTag");
        Set<TagDTO> tags= new HashSet<>();
        tags.add(tagDTO);

        MessageDTO newMessage= new MessageDTO();
        newMessage.setText("Tags");
        newMessage.setTags(tags);

        MessageDTO saved= messageService.createMessage(newMessage,this.testChannel.getId(),null);
        assertNotNull(saved);
        assertFalse(saved.getTags().isEmpty());
        assertEquals(newMessage.getText(),saved.getText());
        assertEquals(newMessage.getTags().size(),saved.getTags().size());
    }

    @Test
    @WithMockUser(username = "user1", authorities = {"CHANNEL_EDITOR"})
    void delete() {
        MessageDTO newMessage= new MessageDTO();
        newMessage.setText("DeleteThis");
        MessageDTO saved= messageService.createMessage(newMessage,testChannel.getId(),null);

        assertTrue(messageService.getAllMessagesFromChannel(testChannel.getId()).contains(saved));
        boolean deleted= messageService.delete(saved.getId());
        assertTrue(deleted);
        assertFalse(messageService.getAllMessagesFromChannel(testChannel.getId()).contains(saved));
    }

    @Test
    @WithMockUser(username = "user1", authorities = {"CHANNEL_EDITOR"})
    void update(){
        MessageDTO newMessage= new MessageDTO();
        newMessage.setText("update");
        MessageDTO saved= messageService.createMessage(newMessage,testChannel.getId(),null);
        assertTrue(messageService.getAllMessagesFromChannel(testChannel.getId()).contains(saved));
        saved.setText("updated");
        messageService.update(saved);
        assertNotNull(saved.getText());
        assertTrue(saved.getText().equals("updated"));
    }

    

}
