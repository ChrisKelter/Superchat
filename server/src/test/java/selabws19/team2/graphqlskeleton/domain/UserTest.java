package selabws19.team2.graphqlskeleton.domain;


import org.junit.Assert;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.mockito.internal.util.collections.Sets;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit4.SpringRunner;
import selabws19.team2.graphqlskeleton.domain.user.*;

import java.util.List;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext
public class UserTest {
    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    @DirtiesContext
    @WithMockUser(username = "admin", authorities = {"ADMIN", "CHANNEL_EDITOR", "USER"})
    public void deleteUser() {
        UserDTO adminUser = userService.load("admin");
        Assert.assertNotNull("Admin user could not be loaded", adminUser);
        UserDTO deleteUser = userService.load("user1");
        Assert.assertNotNull("user1 could not be loaded", deleteUser);

        //delete user
        userService.delete(deleteUser.getUsername());

        UserDTO deletedUser = userService.load("user1");
        Assert.assertNull("Deleted user1 could still be loaded even though it should be deleted", deletedUser);

        for (UserDTO remaining : userService.loadAll()) {
            Assert.assertNotEquals("Deleted user1 could still be loaded via method loadAll even though it sould be deleted", deleteUser.getUsername(), remaining.getUsername());
        }
    }

    @Test
    @DirtiesContext
    @WithMockUser(username = "admin", authorities = {"ADMIN", "CHANNEL_EDITOR", "USER"})
    public void updateUser() {
        UserDTO updateUser = userService.load("user1");
        Assert.assertNotNull("user1 could not be loaded", updateUser);

        updateUser.setPhone("+43666000494");
        userService.updateUser(updateUser, null);

        UserDTO updatedUser = userService.load("user1");
        Assert.assertNotNull("user1 could not be loaded after saved", updatedUser);
        Assert.assertEquals("user1 does not have a the correct phone number saved", "+43666000494", updatedUser.getPhone());
    }

    @Test
    @DirtiesContext
    @WithMockUser(username = "admin", authorities = {"ADMIN", "CHANNEL_EDITOR", "USER"})
    public void createUser() {
        DepartmentDTO departmentDTO = new DepartmentDTO();
        departmentDTO.setName("NEW Department");

        UserDTO createUser = new UserDTO();
        createUser.setUsername("createUsername");
        createUser.setPassword("password");
        createUser.setEnabled(true);
        createUser.setFirstName("New");
        createUser.setLastName("User");
        createUser.setEmail("new@user.com");
        createUser.setPhone("+33 4444 5555555");
        createUser.setOffice("Office 300");
        createUser.setEmailProperty(EmailProperty.NEVER);
        createUser.setDepartment(departmentDTO);
        createUser.setRoles(Sets.newSet(UserRole.USER));
        userService.createUser(createUser, null);

        UserDTO createdUser = userService.load("createUsername");
        Assert.assertNotNull("New user could not be loaded", createdUser);
        Assert.assertEquals("New created user does not have the correct username", "createUsername", createdUser.getUsername());
        Assert.assertTrue("New created user does not have the correct password", passwordEncoder.matches("password", createdUser.getPassword()));
        Assert.assertEquals("New created user does not have the correct firstname", "New", createdUser.getFirstName());
        Assert.assertEquals("New created user does not have the correct lastname", "User", createdUser.getLastName());
        Assert.assertEquals("New created user does not have the correct email address", "new@user.com", createdUser.getEmail());
        Assert.assertEquals("New created user does not have the correct phone number", "+33 4444 5555555", createdUser.getPhone());
        Assert.assertTrue("New created user does not have the role USER", createdUser.getRoles().contains(UserRole.USER));
        Assert.assertEquals("New created user does not have the correct EmailProperty", EmailProperty.NEVER, createdUser.getEmailProperty());
        Assert.assertEquals("New created user does not have the correct department", "NEW Department", createdUser.getDepartment().getName());
        Assert.assertEquals("New created user does not have the correct office", "Office 300", createdUser.getOffice());
    }

    @Test
    public void loadUnauthenticated() {
        Assertions.assertThrows(org.springframework.security.authentication.AuthenticationCredentialsNotFoundException.class, () -> {
            List<UserDTO> allUser = userService.loadAll();
        });
    }


    @Test
    @WithMockUser(username = "user1", authorities = {"USER"})
    public void authenticatedLoadUser() {
        UserDTO user = userService.load("user1");
        Assert.assertEquals("Loaded wrong user", "user1", user.getUsername());
    }

    @Test
    @DirtiesContext
    @WithMockUser(username = "user1", authorities = {"USER"})
    public void deleteUnauthenticated() {
        boolean result = userService.delete("user1");
        Assert.assertFalse("Delete user1 should fail", result);
    }

    @Test
    @DirtiesContext
    @WithMockUser(username = "user1", authorities = {"USER"})
    public void changeOwnPassword(){
        String newPassword = "passwd2";
        UserDTO user = userService.load("user1");
        user.setPassword(newPassword);
        boolean pwSuccess = userService.updatePasswordOfCurrentUser("passwd", newPassword);
        Assert.assertTrue("change password successful", pwSuccess);
        UserDTO updatedUser = userService.load("user1");
        Assert.assertNotNull("loaded user should not be null", updatedUser);
        Assert.assertTrue("changed password is wrong [SUCCESS]", passwordEncoder.matches("passwd2", updatedUser.getPassword()));
    }

    @Test
    @DirtiesContext
    @WithMockUser(username = "user1", authorities = {"USER"})
    public void changeOwnPasswordFail(){
        String newPassword = "passwd2";
        UserDTO user = userService.load("user1");
        user.setPassword(newPassword);
        boolean pwFail = userService.updatePasswordOfCurrentUser("OK", newPassword);
        Assert.assertFalse("change password should fail", pwFail);
        UserDTO updatedUser = userService.load("user1");
        Assert.assertNotNull("loaded user should not be null", updatedUser);
        Assert.assertNotEquals("changed password should be equal to new password [FAIL]", "passwd2", updatedUser.getPassword());
    }

    @Test
    @DirtiesContext
    @WithMockUser(username = "user1", authorities = {"USER"})
    public void allDepartments() {
        List<DepartmentDTO> all = userService.allDepartments();
        Assert.assertNotNull("List with all departments should not be null", all);
        for (DepartmentDTO departmentDTO : all) {
            Assert.assertNotNull("deparment should not be null", departmentDTO);
        }
        Assert.assertEquals("Number of all departments should be 3", 3, all.size());
    }

    @Test
    @WithMockUser(value = "user1", authorities = {"USER"})
    public void updatePasswordOfOtherUserFail() {
        boolean fail = userService.updatePassword("user2", "passwd2");
        Assert.assertFalse("update password should fail [PW CHANGE FAIL]", fail);
        UserDTO otherUser = userService.load("user2");
        Assert.assertNotNull("loaded user2 should not be null  [PW CHANGE FAIL]", otherUser);
        Assert.assertFalse("the passwords should not match because update should fail [PW CHANGE FAIL]", passwordEncoder.matches("passwd2", otherUser.getPassword()));
    }

    @Test
    @DirtiesContext
    @WithMockUser(value = "admin", authorities = {"ADMIN", "USER", "CHANNEL_CREATOR"})
    public void updatePasswordOfOtherUser() {
        boolean success = userService.updatePassword("user2", "passwd2");
        Assert.assertTrue("update password should not fail [PW CHANGE success]", success);
        UserDTO otherUser = userService.load("user2");
        Assert.assertNotNull("loaded user2 should not be null [PW CHANGE success]", otherUser);
        Assert.assertTrue("the passwords after change should match [PW CHANGE success]", passwordEncoder.matches("passwd2", otherUser.getPassword()));
    }

    @Test
    @WithMockUser(value = "admin", authorities = {"ADMIN", "USER", "CHANNEL_CREATOR"})
    public void loadEmailLists() {
        List<UserDTO> daily = userService.loadAllUsersEmailDaily();
        Assert.assertNotNull("list with user with EmailProperty DAILY should not be null", daily);
        List<UserDTO> weekly = userService.loadAllUsersEmailWeekly();
        Assert.assertNotNull("list with user with EmailProperty WEEKLY should not be null", weekly);
        List<UserDTO> monthly = userService.loadAllUsersEmailMonthly();
        Assert.assertNotNull("list with user with EmailProperty MONTHLY should not be null", monthly);
    }

}
