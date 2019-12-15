package selabws19.team2.graphqlskeleton.domain2.user;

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

    public User load(String username) {
        return userRepository.findFirstByUsername(username);
    }

    public List<User> loadAll() {
        return userRepository.findAll();
    }

    public User save(User user) {
        if (exists(user.getUsername())) {
            user.setUpdateDate(new Date());
        } else {
            user.setCreateDate(new Date());
            user.setUpdateDate(new Date());
        }

        return userRepository.save(user);
    }

    public User setRoles(User user, Set<UserRole> roles) {
        if(exists(user.getUsername())) {
            user.setRoles(roles);
            return save(user);
        }
        return null;
    }

    public void delete(User user) {
        userRepository.delete(user);
    }

    public boolean exists(String username) {
        return userRepository.existsByUsername(username);
    }
}
