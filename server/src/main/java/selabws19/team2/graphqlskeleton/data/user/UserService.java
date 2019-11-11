package selabws19.team2.graphqlskeleton.data.user;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service for accessing and manipulating user data.
 * @author Christopher Kelter
 */
@Service
public class UserService implements Serializable {
    @Autowired
    private UserRepository userRepository;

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
        return userRepository.save(user);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    public User setRoles(User user, List<String> roles) {
        Set<UserRole> userRoles = roles.stream().map(UserRole::valueOf).collect(Collectors.toSet());
        user.setRoles(userRoles);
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
            return load(auth.getName());
    }
}
