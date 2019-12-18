package selabws19.team2.graphqlskeleton.domain.user;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Set;

@Component
class UserUtil {
    private UserRepository userRepository;

    public UserUtil(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @PreAuthorize("hasAuthority('ADMIN') or #username eq authentication.name")
    public User load(String username) {
        return userRepository.findFirstByUsername(username);
    }

    public List<User> loadAll() {
        return userRepository.findAll();
    }

    @PreAuthorize("hasAuthority('ADMIN') or #user.username eq authentication.name")
    public User save(User user) {
        if (exists(user.getUsername())) {
            user.setUpdateDate(new Date());
        } else {
            user.setCreateDate(new Date());
            user.setUpdateDate(new Date());
        }

        return userRepository.save(user);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    public User setRoles(User user, Set<UserRole> roles) {
        if(exists(user.getUsername())) {
            user.setRoles(roles);
            return save(user);
        }
        return null;
    }

    @PreAuthorize("hasAuthority('PW_RESET') or #username eq authentication.name")
    public User resetPassword(String username, String password) {
        User user = load(username);
        user.setPassword(password);
        return save(user);
    }

    @PreAuthorize("hasAuthority('ADMIN') and #user.username ne authentication.name")
    public void delete(User user) {
        userRepository.delete(user);
    }

    @PreAuthorize("isFullyAuthenticated()")
    public boolean exists(String username) {
        return userRepository.existsByUsername(username);
    }
}
