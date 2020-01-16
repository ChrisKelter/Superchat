package selabws19.team2.graphqlskeleton.domain.messaging;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.Before;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.reactivestreams.Publisher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.event.annotation.BeforeTestMethod;
import org.springframework.test.context.junit4.SpringRunner;
import selabws19.team2.graphqlskeleton.domain.messaging.DTO.ChannelDTO;
import selabws19.team2.graphqlskeleton.domain.messaging.DTO.MessageDTO;
import selabws19.team2.graphqlskeleton.domain.messaging.DTO.TagDTO;
import selabws19.team2.graphqlskeleton.domain.user.UserDTO;
import selabws19.team2.graphqlskeleton.domain.user.UserService;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

@RunWith(SpringRunner.class)
@DirtiesContext
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class MessageServiceTest {

    @Autowired
    private ChannelService channelService;


    @Autowired
    private MessageService messageService;

    @Autowired
    private TagService tagService;

    public ChannelDTO testChannel;
    public MessageDTO messageDTO;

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

        MessageDTO saved= messageService.createMessage(newMessage,this.testChannel.getId(),null);
        assertNotNull(saved);
        assertEquals(newMessage.getText(),saved.getText());
    }

    @Test
    @WithMockUser(username = "user1", authorities = {"CHANNEL_EDITOR"})
    void createMessage(){
        TagDTO tag1= new TagDTO();
        TagDTO tag2= new TagDTO();
        tag1.setName("#testTag");
        tag2.setName("#testTag2");

        Set<TagDTO> tagSet1= new HashSet<>();
        Set<TagDTO> tagSet2= new HashSet<>();
        tagSet1.add(tag1);
        tagSet2.add(tag1);
        tagSet2.add(tag2);

        MessageDTO newMessage= new MessageDTO();
        MessageDTO newMessage1= new MessageDTO();
        MessageDTO newMessage2= new MessageDTO();

        newMessage.setText("Tags");
        newMessage.setTags(tagSet1);

        newMessage1.setText("Tags1");
        newMessage1.setTags(tagSet1);

        newMessage2.setText("Tags2");
        newMessage2.setTags(tagSet2);

        MessageDTO saved= messageService.createMessage(newMessage,this.testChannel.getId(),null);
        //Save message with same Tag
        MessageDTO saved1= messageService.createMessage(newMessage1,this.testChannel.getId(),null);
        //Save message with same and different Tag
        MessageDTO saved2= messageService.createMessage(newMessage2,this.testChannel.getId(),null);

        assertNotNull(saved);
        assertNotNull(saved1);
        assertNotNull(saved2);

        assertNotNull(messageService.getTag(tag1.getName()));
        assertNull(messageService.getTag(tag2.getName()));

        assertFalse(saved.getTags().isEmpty());
        assertFalse(saved.getTags().isEmpty());

        assertEquals(newMessage.getText(),saved.getText());
        assertEquals(newMessage.getTags().size(),saved.getTags().size());
        assertEquals(newMessage.getTags().size(),newMessage1.getTags().size());
    }

    @Test
    @WithMockUser(username = "user1", authorities = {"CHANNEL_EDITOR"})
    void writeIntoBlockedChannel(){
        MessageDTO newMessage = new MessageDTO();
        newMessage.setText("testmessage");
        testChannel.setIsBlocked(true);
        testChannel= channelService.update(testChannel);
        assertNull(messageService.createMessage(newMessage,testChannel.getId(),null));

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

    @Test
    @WithMockUser(username = "user1", authorities = {"CHANNEL_EDITOR"})
    void getAllMessagesFromChannel(){
        MessageDTO m1= new MessageDTO();
        MessageDTO m2= new MessageDTO();
        MessageDTO m3= new MessageDTO();

        m1.setText("message1");
        m2.setText("message2");
        m3.setText("message3");


        MessageDTO s1= messageService.createMessage(m1,testChannel.getId(),null);
        MessageDTO s2= messageService.createMessage(m2,testChannel.getId(),null);
        MessageDTO s3= messageService.createMessage(m3,testChannel.getId(),null);

        Collection<MessageDTO> messages= messageService.getAllMessagesFromChannel(testChannel.getId());
        assertNotNull(messages);
        assertTrue(messages.contains(s1));
        assertTrue(messages.contains(s2));
        assertTrue(messages.contains(s3));

        boolean deleted1= messageService.delete(s1.getId());
        assertTrue(deleted1);

        Collection<MessageDTO> messages1= messageService.getAllMessagesFromChannel(testChannel.getId());
        assertFalse(messages1.contains(s1));
        assertNull(messageService.getAllMessagesFromChannel(2));

    }

    @Test
    @WithMockUser(username = "user1", authorities = {"CHANNEL_EDITOR"})
    void getLiveMessages(){
        Publisher<Collection<MessageDTO>> messageCollection= messageService.getLiveMessages(testChannel.getId());
        assertNotNull(messageCollection);
        assertNull(messageService.getLiveMessages(2));
    }

}
