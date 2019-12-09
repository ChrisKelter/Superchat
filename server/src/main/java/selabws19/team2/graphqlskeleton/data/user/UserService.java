package selabws19.team2.graphqlskeleton.data.user;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import selabws19.team2.graphqlskeleton.data.log.LogEvent;
import selabws19.team2.graphqlskeleton.data.log.LogService;

import java.io.Serializable;
import java.util.Collection;
import java.util.Set;

/**
 * Service for accessing and manipulating user data.
 * @author Christopher Kelter, Lukas Dötlinger
 */
@Service
public class UserService implements Serializable {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LogService logService;

    private Logger logger = LoggerFactory.getLogger(UserService.class);

    @PreAuthorize("hasAuthority('ADMIN') or #username eq authentication.name")
    public User load(String username) {
        return userRepository.findFirstByUsername(username);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    public Collection<User> getAllUsers() {
        return userRepository.findAll();
    }

    @PreAuthorize("hasAuthority('ADMIN') or #user.username eq authentication.name")
    public User save(User user) {
        // TODO: Refactor log statement (created for testing purpose)
        logService.log(user.getUsername(), LogEvent.LOGIN, "saved his settings");
        return userRepository.save(user);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    public User setRoles(User user, Set<UserRole> roles) {
        user.setRoles(roles);
        return save(user);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    public boolean usernameExists(String username) {
        return userRepository.existsByUsername(username);
    }

    @PreAuthorize("hasAuthority('ADMIN') and #user.username ne authentication.name")
    public void delete(User user) {
        userRepository.delete(user);
        logger.info("user deleted");
    }

    public User loadAuthenticated(){
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? load(auth.getName()) : null;
    }

}
