package selabws19.team2.graphqlskeleton.domain.messaging;

import org.junit.Assert;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit4.SpringRunner;
import selabws19.team2.graphqlskeleton.application.resolver.ChannelResolver;
import selabws19.team2.graphqlskeleton.domain.messaging.DTO.ChannelDTO;
import selabws19.team2.graphqlskeleton.domain.user.UserDTO;
import selabws19.team2.graphqlskeleton.domain.user.UserService;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;


@RunWith(SpringRunner.class)
@DirtiesContext
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ChannelServiceTest {



    @Autowired
    ChannelResolver channelResolver;

    @Autowired
    private UserService userService;
    @Autowired private ChannelService channelService;

    @Test
    @WithMockUser(username = "user2345", authorities = {"USER"})
    void getEmptyInvitations() {
        Set<ChannelDTO> invitations = channelResolver.invitations();

        assertNotNull(invitations);
        assertTrue(invitations.isEmpty());
    }

    @Test
    @WithMockUser(username = "user1", authorities = {"CHANNEL_EDITOR"})
    void create() {
        ChannelDTO newChannel = new ChannelDTO();
        newChannel.setName("Cool new Channel");

        ChannelDTO savedChannel = channelResolver.createChannel(newChannel);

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

        ChannelDTO savedChannel = channelResolver.createChannel(newChannel);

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
        ChannelDTO savedChannel = channelResolver.createChannel(newChannel);
        int channelId = savedChannel.getId();

        ChannelDTO loadedChannel = channelResolver.channelById(channelId);

        assertNotNull(loadedChannel);
        assertEquals(savedChannel, loadedChannel);
        assertEquals(savedChannel.getName(), loadedChannel.getName());
    }


    @Test
    @WithMockUser(username = "user1", authorities = {"CHANNEL_EDITOR"})
    void getAllAsEditor() {
        ChannelDTO newChannel1 = new ChannelDTO();
        ChannelDTO newChannel2 = new ChannelDTO();
        newChannel1.setName("Cool new Channel 1");
        newChannel2.setName("Cool new Channel 2");
        ChannelDTO savedChannel1 = channelResolver.createChannel(newChannel1);
        ChannelDTO savedChannel2 = channelResolver.createChannel(newChannel2);


        Set<ChannelDTO> loadedChannels = channelResolver.allChannels();
        assertNotNull(loadedChannels);
        assertFalse(loadedChannels.isEmpty());

        assertTrue(loadedChannels.contains(savedChannel1));
        assertTrue(loadedChannels.contains(savedChannel2));
    }

    @Test
    @WithMockUser(username = "user1", authorities = {"CHANNEL_EDITOR"})
    void getAllAsUser() {
        ChannelDTO publicChannel = new ChannelDTO();
        publicChannel.setName("Cool new Channel 1");
        publicChannel.setIsPublic(true);
        ChannelDTO privateChannel = new ChannelDTO();
        privateChannel.setName("Cool new Channel 2");
        privateChannel.setIsPublic(false);
        publicChannel = channelResolver.createChannel(publicChannel);
        privateChannel = channelResolver.createChannel(privateChannel);


        changeUser("user2", "USER");
        Set<ChannelDTO> loadedChannels = channelResolver.allChannels();
        assertNotNull(loadedChannels);
        assertFalse(loadedChannels.isEmpty());

        assertTrue(loadedChannels.contains(publicChannel));
        assertFalse(loadedChannels.contains(privateChannel));
    }


    @Test
    @WithMockUser(username = "user1", authorities = {"CHANNEL_EDITOR"})
    void update() {
        ChannelDTO newChannel = new ChannelDTO();
        newChannel.setName("Cool new Channel");
        ChannelDTO savedChannel = channelResolver.createChannel(newChannel);

        savedChannel.setName("Blabla");
        savedChannel.setIsPublic(true);
        ChannelDTO updatedChannel = channelResolver.updateChannel(savedChannel);

        assertEquals(savedChannel, updatedChannel);
        assertEquals(savedChannel.getName(), updatedChannel.getName());
        assertEquals(savedChannel.getIsPublic(), updatedChannel.getIsPublic());
    }

    @Test
    @WithMockUser(username = "user1", authorities = {"CHANNEL_EDITOR"})
    void delete() {
        ChannelDTO newChannel = new ChannelDTO();
        newChannel.setName("Cool new Channel");
        ChannelDTO savedChannel = channelResolver.createChannel(newChannel);
        int channelCount = channelResolver.allChannels().size();
        assertTrue(channelResolver.allChannels().contains(savedChannel));

        boolean deleted = channelResolver.deleteChannel(savedChannel.getId());

        assertTrue(deleted);
        assertFalse(channelResolver.allChannels().contains(savedChannel));
        assertEquals(channelCount - 1, channelResolver.allChannels().size());
    }

    @Test
    @WithMockUser(username = "user1", authorities = {"CHANNEL_EDITOR", "USER"})
    void join() {
        ChannelDTO newChannel = new ChannelDTO();
        newChannel.setName("Cool new Channel");
        newChannel.setIsPublic(true);
        ChannelDTO savedChannel = channelResolver.createChannel(newChannel);

        int id = savedChannel.getId();


        changeUser("user2", "USER");
        ChannelDTO joinedChannel = channelResolver.joinChannel(id);
        assertNotNull(joinedChannel);
        assertTrue(joinedChannel.getUsers().stream().anyMatch(userDTO -> userDTO.username.equals("user2")));
        assertTrue(channelResolver.channelById(id).getUsers().stream().anyMatch(userDTO -> userDTO.username.equals("user2")));
    }

    @Test
    @WithMockUser(username = "user1", authorities = {"CHANNEL_EDITOR", "USER"})
    void invite() {
        ChannelDTO newChannel = new ChannelDTO();
        newChannel.setName("Cool new Channel");
        newChannel.setIsPublic(false);
        ChannelDTO savedChannel = channelResolver.createChannel(newChannel);

        UserDTO toInvite = userService.loadAll().get(4);

        boolean invited = channelResolver.inviteUsers(savedChannel.getId(), Collections.singleton(toInvite));
        assertTrue(invited);

        boolean invitedAgain = channelResolver.inviteUsers(savedChannel.getId(), Collections.singleton(toInvite));
        assertFalse(invitedAgain);

        assertTrue(channelResolver.channelById(savedChannel.getId()).getInvited().contains(toInvite));
    }

    @Test
    @WithMockUser(username = "user1", authorities = {"CHANNEL_EDITOR", "USER"})
    void unInvite() {
        ChannelDTO newChannel = new ChannelDTO();
        newChannel.setName("Cool new Channel");
        newChannel.setIsPublic(false);
        ChannelDTO savedChannel = channelResolver.createChannel(newChannel);
        UserDTO toInvite = userService.loadAll().get(4);
        int channelId = savedChannel.getId();
        channelResolver.inviteUsers(channelId, Collections.singleton(toInvite));

        boolean unInvited = channelResolver.unInviteUsers(channelId, Collections.singleton(toInvite));
        assertTrue(unInvited);

        ChannelDTO updatedChannel = channelResolver.channelById(channelId);
        assertFalse(updatedChannel.getInvited().contains(toInvite));
    }

    @Test
    @WithMockUser(username = "user1", authorities = {"CHANNEL_EDITOR", "USER"})
    void invitationsByUser() {
        ChannelDTO newChannel = new ChannelDTO();
        newChannel.setName("Cool new Channel");
        newChannel.setIsPublic(false);
        newChannel = channelResolver.createChannel(newChannel);
        int id = newChannel.getId();
        UserDTO user2 = userService.load("user2");
        channelResolver.inviteUsers(id, Collections.singleton(user2));

        Set<ChannelDTO> invitedChannels = channelService.invitationsByUser(user2);
        assertNotNull(invitedChannels);
        assertFalse(invitedChannels.isEmpty());
        assertTrue(invitedChannels.contains(newChannel));
    }

    @Test
    @WithMockUser(username = "user1", authorities = {"CHANNEL_EDITOR", "USER"})
    void invitationSubscription() {
        ChannelDTO newChannel = new ChannelDTO();
        newChannel.setName("Cool new Channel");
        newChannel.setIsPublic(false);

        ChannelDTO createdChannel = channelResolver.createChannel(newChannel);
        int id = createdChannel.getId();

        UserDTO user2 = userService.load("user2");
        channelResolver.inviteUsers(id, Collections.singleton(user2));

        changeUser("user2", "USER");
        Publisher<Set<ChannelDTO>> subscription = channelResolver.invitationSubscription();
        assertNotNull(subscription);

        subscription.subscribe(new Subscriber<Set<ChannelDTO>>() {
            @Override
            public void onSubscribe(Subscription s) {}
            @Override
            public void onNext(Set<ChannelDTO> channelDTOS) {
                Assert.assertTrue(channelDTOS.contains(createdChannel));
            }
            @Override
            public void onError(Throwable t) {
                Assert.fail();
            }
            @Override
            public void onComplete() {}
        });
    }




    @Test
    @WithMockUser(username = "user1", authorities = {"CHANNEL_EDITOR", "USER"})
    void removeInvitation() {
        ChannelDTO newChannel = new ChannelDTO();
        newChannel.setName("Cool new Channel");
        newChannel.setIsPublic(false);
        ChannelDTO savedChannel = channelResolver.createChannel(newChannel);
        UserDTO toInvite = userService.load("user2");
        int channelId = savedChannel.getId();
        channelResolver.inviteUsers(channelId, Collections.singleton(toInvite));

        changeUser("user2", "USER");
        boolean removed = channelResolver.removeInvitation(channelId);
        assertTrue(removed);

        changeUser("user1", "CHANNEL_EDITOR", "USER");

        ChannelDTO updatedChannel = channelResolver.channelById(channelId);
        assertFalse(updatedChannel.getInvited().contains(toInvite));
    }


    @Test
    @WithMockUser(username = "user1", authorities = {"CHANNEL_EDITOR", "USER"})
    void removeUsers() {
        ChannelDTO newChannel = new ChannelDTO();
        newChannel.setName("Cool new Channel");
        newChannel.setIsPublic(false);
        ChannelDTO savedChannel = channelResolver.createChannel(newChannel);
        UserDTO toInvite = userService.load("user2");
        int channelId = savedChannel.getId();
        channelResolver.inviteUsers(channelId, Collections.singleton(toInvite));
        Set<UserDTO> userset = userService.loadAll().stream().filter(userDTO -> userDTO.roles.size() == 1).collect(Collectors.toSet());

        channelResolver.addModerators(channelId, userset);
        savedChannel = channelResolver.channelById(channelId);
        assertTrue(savedChannel.getUsers().containsAll(userset));

        boolean removed = channelResolver.removeUsers(channelId, userset);
        assertTrue(removed);

        savedChannel = channelResolver.channelById(channelId);

        Set<UserDTO> users = savedChannel.getUsers();
        users.retainAll(userset);
        assertTrue(users.isEmpty());
    }

    @Test
    @WithMockUser(username = "user1", authorities = {"CHANNEL_EDITOR", "USER"})
    void addSubChannel() {
        ChannelDTO newChannel = new ChannelDTO();
        newChannel.setName("Cool new Channel");
        newChannel.setIsPublic(false);
        ChannelDTO savedChannel = channelResolver.createChannel(newChannel);

        String subchannelName = "Fancy Subchannel";
        ChannelDTO channelWithSub = channelResolver.addSubChannel(savedChannel.getId(), subchannelName);
        assertNotNull(channelWithSub);
        assertNotNull(channelWithSub.getSubChannels());
        assertEquals(1, channelWithSub.getSubChannels().size());
        assertTrue(channelWithSub.getSubChannels().stream().anyMatch(subChannelDTO -> subChannelDTO.getName().equals(subchannelName)));
    }


    @Test
    @WithMockUser(username = "user1", authorities = {"CHANNEL_EDITOR", "USER"})
    void addModerators() {
        ChannelDTO newChannel = new ChannelDTO();
        newChannel.setName("Cool new Channel");
        newChannel.setIsPublic(false);
        ChannelDTO savedChannel = channelResolver.createChannel(newChannel);
        int channelId = savedChannel.getId();

        Set<UserDTO> toAdd = new HashSet<>(userService.loadAll().subList(0, 6));


        boolean moderatorsAdded = channelResolver.addModerators(channelId, toAdd);

        assertTrue(moderatorsAdded);

        assertTrue(channelResolver.channelById(channelId).getModerators().containsAll(toAdd));
    }

    @Test
    @WithMockUser(username = "user1", authorities = {"CHANNEL_EDITOR", "USER"})
    void removeAllModerators() {
        ChannelDTO newChannel = new ChannelDTO();
        newChannel.setName("Cool new Channel");
        newChannel.setIsPublic(false);
        ChannelDTO savedChannel = channelResolver.createChannel(newChannel);
        int channelId = savedChannel.getId();

        Set<UserDTO> allModerators = channelResolver.channelById(channelId).getModerators();

        boolean allRemoved = channelResolver.removeModerators(channelId, allModerators);

        assertFalse(allRemoved);
        assertFalse(channelResolver.channelById(channelId).getModerators().isEmpty());
    }

    @Test
    @WithMockUser(username = "user1", authorities = {"USER", "CHANNEL_EDITOR"})
    void removeModerator() {
        ChannelDTO newChannel = new ChannelDTO();
        newChannel.setName("Cool new Channel");
        newChannel.setIsPublic(false);
        ChannelDTO savedChannel = channelResolver.createChannel(newChannel);
        int channelId = savedChannel.getId();

        UserDTO user = userService.loadAll().get(3);
        channelResolver.addModerators(channelId, Collections.singleton(user));

        boolean removedModerators = channelResolver.removeModerators(channelId, Collections.singleton(user));
        assertTrue(removedModerators);
        assertFalse(channelResolver.channelById(channelId).getModerators().contains(user));
    }

    /**
     * Changes the currently Authenticated user to a given one with given roles
     * @param username
     * @param roles
     */
    private void changeUser(String username, String... roles){
        Authentication authentication = new UsernamePasswordAuthenticationToken(username, null,
                AuthorityUtils.createAuthorityList(roles));
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}
