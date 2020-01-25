package selabws19.team2.graphqlskeleton.domain.user;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import selabws19.team2.graphqlskeleton.domain.authentication.AuthenticationService;
import selabws19.team2.graphqlskeleton.domain.log.LogEvent;
import selabws19.team2.graphqlskeleton.domain.log.LogService;
import selabws19.team2.graphqlskeleton.domain.storage.StorageService;

import javax.servlet.http.Part;
import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * UserService offers the methods of the UserManagement Domain
 * @author Christopher Kelter
 * @version 2.0
 */
@Service
public class UserService {
    private final Logger logger = LoggerFactory.getLogger(UserService.class);
    private final UserUtil userUtil;
    private final StorageService storageService;
    private final DepartmentUtil departmentUtil;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final LogService logService;
    private AuthenticationService authenticationService;

    public UserService(
            @Lazy AuthenticationService authenticationService,
            UserUtil userUtil,
            StorageService storageService,
            DepartmentUtil departmentUtil,
            PasswordEncoder passwordEncoder,
            UserRepository userRepository,
            LogService logService) {
        this.authenticationService = authenticationService;
        this.userUtil = userUtil;
        this.storageService = storageService;
        this.departmentUtil = departmentUtil;
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
        this.logService = logService;
    }

    /**
     * Loads {@link UserDTO} identified by its username
     * @param username of {@link UserDTO} to load
     * @return {@link UserDTO}
     */
    public UserDTO load(String username) {
        User user = userRepository.findFirstByUsername(username);
        return UserFactory.createUserDTO(user);
    }

    /**
     * Loads Set of {@link UserRole} of a {@link User}
     * @param username of {@link User}
     * @return Set of {@link UserRole} of {@link User}
     */
    public Set<UserRole> loadRoles(String username) {
        return userUtil.loadRoles(username);
    }

    /**
     * Loads all available {@link UserDTO}
     * @return List of {@link UserDTO}
     */
    public List<UserDTO> loadAll() {
        List<User> users = userUtil.loadAll();
        return UserFactory.createUserDTO(users);
    }

    /**
     * Creates a new {@link User}
     * @param userDTO that contains the data to save
     * @param avatar of user
     * @return {@link User}
     */
    public UserDTO createUser(UserDTO userDTO, Part avatar) {
        if (!userUtil.exists(userDTO.getUsername())) {
            User createUser = new User();

            // save avatar if uploaded
            if(avatar != null) {
                try {
                    String fileName = storageService.store(avatar);
                    createUser.setAvatar(fileName);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            //create department if no exists add assign to user
            Department convertedDepartment = DepartmentFactory.createEntity(userDTO.getDepartment());
            Department userDepartment = departmentUtil.load(convertedDepartment);
            createUser.setDepartment(userDepartment);

            createUser.setEmailProperty(userDTO.getEmailProperty());
            createUser.setOffice(userDTO.getOffice());
            createUser.setPhone(userDTO.getPhone());
            createUser.setUsername(userDTO.getUsername());
            createUser.setFirstName(userDTO.getFirstName());
            createUser.setLastName(userDTO.getLastName());
            createUser.setPassword(passwordEncoder.encode(userDTO.getPassword()));
            createUser.setEnabled(userDTO.isEnabled());
            createUser.setRoles(userDTO.getRoles());
            createUser.setEmail(userDTO.getEmail());

            // saves in database
            logger.info("new user created with username " + userDTO.getUsername());
            User savedUser =  userUtil.save(createUser);
            saveUsersInOtherDomains(savedUser); //saves user in other domains
            return UserFactory.createUserDTO(savedUser);
        } else {
            logger.info("user already existed");
            return null;    //username already exists
        }
    }

    /**
     * Updates an existing {@link User}
     * @param userDTO that contains the new data
     * @param avatar to replace
     * @return updated {@link UserDTO}
     */
    public UserDTO updateUser(UserDTO userDTO, Part avatar) {
        if (userUtil.exists(userDTO.getUsername())) {
            User updateUser = userUtil.load(userDTO.getUsername());
            Department oldDepartment = updateUser.getDepartment();

            // save avatar if uploaded
            if(avatar != null) {
                try {
                    String fileName = storageService.store(avatar);
                    updateUser.setAvatar(fileName);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }


            //create department if no exists add assign to user
            Department convertedDepartment = DepartmentFactory.createEntity(userDTO.getDepartment());
            Department userDepartment = departmentUtil.load(convertedDepartment);
            updateUser.setDepartment(userDepartment);

            updateUser.setEmailProperty(userDTO.getEmailProperty());
            updateUser.setEmail(userDTO.getEmail());
            updateUser.setOffice(userDTO.getOffice());
            updateUser.setPhone(userDTO.getPhone());
            updateUser.setFirstName(userDTO.getFirstName());
            updateUser.setLastName(userDTO.getLastName());
            updateUser.setEnabled(userDTO.isEnabled());
            if (!(userDTO.getPassword() == null || userDTO.getPassword().equals("null") || userDTO.getPassword().isEmpty())) {
                updateUser.setPassword(passwordEncoder.encode(userDTO.getPassword()));
            }



            // if department has changed
            if(oldDepartment != null && !oldDepartment.equals(updateUser.getDepartment())) {
                // delete department if it is not assigned to other users
                departmentUtil.delete(oldDepartment);
            }
            User savedUser = userUtil.save(updateUser);
            try {
                savedUser = userUtil.setRoles(savedUser, userDTO.getRoles());
            } catch (Exception e) {
                e.printStackTrace();
            }

            return UserFactory.createUserDTO(savedUser);
        }

        else {
            return null;    //user does not exist
        }
    }

    /**
     * Loads all existing departments
     * @return List of {@link DepartmentDTO}
     */
    public List<DepartmentDTO> allDepartments() {
        List<Department> departments = this.departmentUtil.loadAll();
        return DepartmentFactory.createDTO(departments);
    }

    /**
     * Deletes a {@link User} identified by its username
     */
    public boolean delete(String username) {
        User user = userUtil.load(username);
        try {
            userUtil.delete(user);
            String currentUser = SecurityContextHolder.getContext().getAuthentication().getName();
            logService.log(currentUser, LogEvent.USER_DELETE, "deleted user "+username);
            return true;
        } catch (AccessDeniedException e) {
            return false;   //tried do delete own user
        }
    }

    /**
     * Updates the password of a {@link User} identified by the username
     * @param username of {@link User}
     * @param password raw new password (this method will encode the password)
     * @return true if replacement was successful
     */
    public boolean updatePassword(String username, String password) {
        try {
            userUtil.updatePassword(username, passwordEncoder.encode(password));
            logger.info("updated password of '{}'", username);
            return true;
        } catch (Exception e) {
            logger.error("Not authorised to reset password");
            return false;
        }

    }

    /**
     * Updates the password of the currently logged in {@link User}
     * the password will be overwritten if the oldPassword matches with the currently saved password
     * @param oldPassword of current {@link User} to check
     * @param newPassword to set
     * @return true if password updated successfully
     */
    public boolean updatePasswordOfCurrentUser(String oldPassword, String newPassword) {
        UserDTO current = authenticationService.loadAuthenticatedUser();
        if (passwordEncoder.matches(oldPassword, current.getPassword())) {
            return updatePassword(current.getUsername(), newPassword);
        }

        else {
            return false;
        }
    }

    /**
     * Loads all users with the {@link EmailProperty#DAILY}
     * @return List of {@link UserDTO}
     */
    public List<UserDTO> loadAllUsersEmailDaily() {
        return loadAll().stream()
                .filter(p -> p.getEmailProperty()!= null && p.getEmailProperty().equals(EmailProperty.DAILY))
                .collect(Collectors.toList());
    }

    /**
     * Loads all users with the {@link EmailProperty#WEEKLY}
     * @return List of {@link UserDTO}
     */
    public List<UserDTO> loadAllUsersEmailWeekly() {
        return loadAll().stream()
                .filter(p -> p.getEmailProperty()!= null && p.getEmailProperty().equals(EmailProperty.WEEKLY))
                .collect(Collectors.toList());
    }

    /**
     * Loads all users with the {@link EmailProperty#MONTHLY}
     * @return List of {@link UserDTO}
     */
    public List<UserDTO> loadAllUsersEmailMonthly() {
        return loadAll().stream()
                .filter(p -> p.getEmailProperty()!= null && p.getEmailProperty().equals(EmailProperty.MONTHLY))
                .collect(Collectors.toList());
    }

    /**
     * Saves user in other domains
     * @param user to save
     */
    private void saveUsersInOtherDomains(User user) {
        UserDTO userDTO = load(user.getUsername());
        authenticationService.saveAuthUser(userDTO);
    }
}
