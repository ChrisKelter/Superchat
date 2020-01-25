package selabws19.team2.graphqlskeleton.domain.channelmanagement;

import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit4.SpringRunner;
import selabws19.team2.graphqlskeleton.domain.messaging.ChannelService;
import selabws19.team2.graphqlskeleton.domain.messaging.DTO.ChannelDTO;
import selabws19.team2.graphqlskeleton.domain.user.UserDTO;
import selabws19.team2.graphqlskeleton.domain.user.UserService;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;


@RunWith(SpringRunner.class)
@DirtiesContext
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ChannelServiceTest {

    @Autowired
    private ChannelService channelService;

    @Autowired
    private UserService userService;

    @Test
    @WithMockUser(username = "user2", authorities = {"USER"})
    void getEmptyInvitations() {
        Set<ChannelDTO> invitations = channelService.invitations();

        assertNotNull(invitations);
        assertTrue(invitations.isEmpty());
    }

    @Test
    @WithMockUser(username = "user1", authorities = {"CHANNEL_EDITOR"})
    void create() {
        ChannelDTO newChannel = new ChannelDTO();
        newChannel.setName("Cool new Channel");

        ChannelDTO savedChannel = channelService.create(newChannel);

        assertNotNull(savedChannel);
        assertNotEquals(0, savedChannel.getId());
        assertEquals(newChannel.getName(), savedChannel.getName());
        assertNotNull(savedChannel.getCreator());
        assertFalse(savedChannel.getIsPublic());
    }
    @Test
    @WithMockUser(username = "user1", authorities = {"CHANNEL_EDITOR"})
    void createPublic() {
        ChannelDTO newChannel = new ChannelDTO();
        newChannel.setName("Cool new Channel");
        newChannel.setIsPublic(true);

        ChannelDTO savedChannel = channelService.create(newChannel);

        assertNotNull(savedChannel);
        assertNotEquals(0, savedChannel.getId());
        assertEquals(newChannel.getName(), savedChannel.getName());
        assertNotNull(savedChannel.getCreator());
        assertTrue(savedChannel.getIsPublic());
    }


    @Test
    @WithMockUser(username = "user1", authorities = {"CHANNEL_EDITOR"})
    void load() {
        ChannelDTO newChannel = new ChannelDTO();
        newChannel.setName("Cool new Channel");
        ChannelDTO savedChannel = channelService.create(newChannel);
        int channelId = savedChannel.getId();

        ChannelDTO loadedChannel = channelService.load(channelId);

        assertNotNull(loadedChannel);
        assertEquals(savedChannel, loadedChannel);
        assertEquals(savedChannel.getName(), loadedChannel.getName());
    }


    @Test
    @WithMockUser(username = "user1", authorities = {"CHANNEL_EDITOR"})
    void getAll() {
        ChannelDTO newChannel1 = new ChannelDTO();
        ChannelDTO newChannel2 = new ChannelDTO();
        newChannel1.setName("Cool new Channel 1");
        newChannel2.setName("Cool new Channel 2");
        ChannelDTO savedChannel1 = channelService.create(newChannel1);
        ChannelDTO savedChannel2 = channelService.create(newChannel2);


        Set<ChannelDTO> loadedChannels = channelService.getAll();
        assertNotNull(loadedChannels);
        assertFalse(loadedChannels.isEmpty());

        assertTrue(loadedChannels.contains(savedChannel1));
        assertTrue(loadedChannels.contains(savedChannel2));
    }


    @Test
    @WithMockUser(username = "user1", authorities = {"CHANNEL_EDITOR"})
    void update() {
        ChannelDTO newChannel = new ChannelDTO();
        newChannel.setName("Cool new Channel");
        ChannelDTO savedChannel = channelService.create(newChannel);

        savedChannel.setName("Blabla");
        savedChannel.setIsPublic(true);
        ChannelDTO updatedChannel = channelService.update(savedChannel);

        assertEquals(savedChannel, updatedChannel);
        assertEquals(savedChannel.getName(), updatedChannel.getName());
        assertEquals(savedChannel.getIsPublic(), updatedChannel.getIsPublic());
    }

    @Test
    @WithMockUser(username = "user1", authorities = {"CHANNEL_EDITOR"})
    void delete() {
        ChannelDTO newChannel = new ChannelDTO();
        newChannel.setName("Cool new Channel");
        ChannelDTO savedChannel = channelService.create(newChannel);
        int channelCount = channelService.getAll().size();
        assertTrue(channelService.getAll().contains(savedChannel));

        boolean deleted = channelService.delete(savedChannel.getId());

        assertTrue(deleted);
        assertFalse(channelService.getAll().contains(savedChannel));
        assertEquals(channelCount - 1, channelService.getAll().size());
    }

    @Test
    @WithMockUser(username = "user1", authorities = {"CHANNEL_EDITOR", "USER"})
    void join() {
        ChannelDTO newChannel = new ChannelDTO();
        newChannel.setName("Cool new Channel");
        ChannelDTO savedChannel = channelService.create(newChannel);

        int id = savedChannel.getId();
        channelService.join(id);

        //TODO: create channel in sql to join as different user
        assertTrue(channelService.load(id).getUsers().stream().anyMatch(userDTO -> userDTO.username.equals("user1")));
    }

    @Test
    @WithMockUser(username = "user1", authorities = {"CHANNEL_EDITOR", "USER"})
    void invite() {
        ChannelDTO newChannel = new ChannelDTO();
        newChannel.setName("Cool new Channel");
        newChannel.setIsPublic(false);
        ChannelDTO savedChannel = channelService.create(newChannel);

        UserDTO toInvite = userService.loadAll().get(4);

        boolean invited = channelService.invite(savedChannel.getId(), Collections.singleton(toInvite));
        assertTrue(invited);

        boolean invitedAgain = channelService.invite(savedChannel.getId(), Collections.singleton(toInvite));
        assertFalse(invitedAgain);

        assertTrue(channelService.load(savedChannel.getId()).getInvited().contains(toInvite));
    }

    @Test
    @WithMockUser(username = "user1", authorities = {"CHANNEL_EDITOR", "USER"})
    void unInvite() {
        ChannelDTO newChannel = new ChannelDTO();
        newChannel.setName("Cool new Channel");
        newChannel.setIsPublic(false);
        ChannelDTO savedChannel = channelService.create(newChannel);
        UserDTO toInvite = userService.loadAll().get(4);
        int channelId = savedChannel.getId();
        channelService.invite(channelId, Collections.singleton(toInvite));

        boolean unInvited = channelService.unInvite(channelId, Collections.singleton(toInvite));
        assertTrue(unInvited);

        ChannelDTO updatedChannel = channelService.load(channelId);
        assertFalse(updatedChannel.getInvited().contains(toInvite));

    }

    @Test
    @WithMockUser(username = "user1", authorities = {"CHANNEL_EDITOR", "USER"})
    void addSubChannel() {
        ChannelDTO newChannel = new ChannelDTO();
        newChannel.setName("Cool new Channel");
        newChannel.setIsPublic(false);
        ChannelDTO savedChannel = channelService.create(newChannel);

        String subchannelName = "Fancy Subchannel";
        ChannelDTO channelWithSub = channelService.addSubChannel(savedChannel.getId(), subchannelName);
        assertNotNull(channelWithSub);
        assertNotNull(channelWithSub.getSubChannels());
        assertEquals(1, channelWithSub.getSubChannels().size());
        assertTrue(channelWithSub.getSubChannels().stream().anyMatch(subChannelDTO -> subChannelDTO.getName().equals(subchannelName)));
    }

    // TODO: Fix this test.
    //@Test
    @WithMockUser(username = "user1", authorities = {"CHANNEL_EDITOR", "USER"})
    void addModerators() {
        ChannelDTO newChannel = new ChannelDTO();
        newChannel.setName("Cool new Channel");
        newChannel.setIsPublic(false);
        ChannelDTO savedChannel = channelService.create(newChannel);
        int channelId = savedChannel.getId();

        Set<UserDTO> toAdd = new HashSet<>(userService.loadAll().subList(0,6));


        boolean moderatorsAdded = channelService.addModerators(channelId, toAdd);

        assertTrue(moderatorsAdded);

        assertTrue(channelService.load(channelId).getModerators().containsAll(toAdd));
    }
    @Test
    @WithMockUser(username = "user1", authorities = {"CHANNEL_EDITOR", "USER"})
    void removeAllModerators() {
        ChannelDTO newChannel = new ChannelDTO();
        newChannel.setName("Cool new Channel");
        newChannel.setIsPublic(false);
        ChannelDTO savedChannel = channelService.create(newChannel);
        int channelId = savedChannel.getId();

        Set<UserDTO> allModerators = channelService.load(channelId).getModerators();

        boolean allRemoved = channelService.removeModerators(channelId, allModerators);

        assertFalse(allRemoved);
        assertFalse(channelService.load(channelId).getModerators().isEmpty());
    }

    @Test
    @WithMockUser(username = "user1", authorities = {"USER", "CHANNEL_EDITOR"})
    void removeModerator() {
        ChannelDTO newChannel = new ChannelDTO();
        newChannel.setName("Cool new Channel");
        newChannel.setIsPublic(false);
        ChannelDTO savedChannel = channelService.create(newChannel);
        int channelId = savedChannel.getId();

        UserDTO user = userService.loadAll().get(3);
        channelService.addModerators(channelId, Collections.singleton(user));

        boolean removedModerators = channelService.removeModerators(channelId, Collections.singleton(user));
        assertTrue(removedModerators);
        assertFalse(channelService.load(channelId).getModerators().contains(user));
    }

}
