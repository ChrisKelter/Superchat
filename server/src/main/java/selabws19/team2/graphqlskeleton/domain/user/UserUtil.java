package selabws19.team2.graphqlskeleton.domain.user;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * Util for accessing and manipulationg {@link User}
 * @author Christopher Kelter
 * @version 1.1
 */
@Component
class UserUtil {
    private UserRepository userRepository;
    private final Logger logger = LoggerFactory.getLogger(UserUtil.class);

    public UserUtil(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Loads a {@link User} identified by its username
     * @param username of user to load
     * @return {@link User}
     */
    @PreAuthorize("hasAuthority('USER')")
    public User load(String username) {
        return userRepository.findFirstByUsername(username);
    }

    /**
     * Loads Set of  {@link UserRole} of {@link User} given by username
     * @param username of {@link User}
     * @return Set of {@link UserRole}
     */
    public Set<UserRole> loadRoles(String username) {
        return userRepository.findFirstByUsername(username).getRoles();
    }

    /**
     * Loads a list of all available {@link User}
     * @return List of {@link User}
     */
    @PreAuthorize("hasAuthority('USER')")
    public List<User> loadAll() {
        return userRepository.findAll();
    }

    /**
     * Saves the given {@link User}. If the user does not exists, the {@link User#updateDate} and {@link User#createDate}
     * will be set with the current TimeStamp and if it does exist just the {@link User#updateDate} will be updated
     * @param user to save
     * @return saved {@link User}
     */
    @PreAuthorize("hasAuthority('ADMIN') or #user.username eq authentication.name")
    public User save(User user) {
        if (exists(user.getUsername())) {
            logger.info("user '{}' has been updated", user.getUsername());
            user.setUpdateDate(new Date());
        } else {
            user.setCreateDate(new Date());
            user.setUpdateDate(new Date());
            logger.info("new user '{}' has been created", user.getUsername());
        }

        return userRepository.save(user);
    }

    /**
     * Set the given Set of {@link UserRole} of the given {@link User} and saves the {@link User}
     * @param user to update and save
     * @param roles to set of user
     * @return updated {@link User}
     */
    @PreAuthorize("hasAuthority('ADMIN')")
    public User setRoles(User user, Set<UserRole> roles) {
        if(exists(user.getUsername())) {
            user.setRoles(roles);
            return save(user);
        }
        return null;
    }

    /**
     * Updates the password of the {@link User} given by its username
     * @param username of {@link User} to set password
     * @param password to set
     * @return updated {@link User}
     */
    @PreAuthorize("hasAnyAuthority('PW_RESET', 'ADMIN') or #username eq authentication.name")
    public User updatePassword(String username, String password) {
        User user = load(username);
        user.setPassword(password);
        return save(user);
    }

    /**
     * Deletes the given {@link User}
     * @param user to delte
     */
    @PreAuthorize("hasAuthority('ADMIN') and #user.username ne authentication.name")
    public void delete(User user) {
        userRepository.delete(user);
    }

    /**
     * Checks if a {@link User} exists by its username
     * @param username to check
     * @return true if {@link User} exists
     */
    @PreAuthorize("hasAuthority('USER')")
    public boolean exists(String username) {
        return userRepository.existsByUsername(username);
    }
}
