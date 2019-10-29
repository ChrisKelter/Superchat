package selabws19.team2.graphqlskeleton.data.user;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

/**
 * Service for accessing and manipulating user data.
 * @author Christopher Kelter
 */
@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    @PreAuthorize("hasAuthority('ADMIN') or #username eq authentication.name")
    public User getUserByUsername(String username) {
        return userRepository.findFirstByUsername(username);
    }
}
