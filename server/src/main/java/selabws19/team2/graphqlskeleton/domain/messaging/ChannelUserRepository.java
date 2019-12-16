package selabws19.team2.graphqlskeleton.domain.messaging;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Repository;
import selabws19.team2.graphqlskeleton.domain.user.UserDTO;
import selabws19.team2.graphqlskeleton.domain.user.UserService;

@Repository
class ChannelUserRepository {

    private final Factory factory;

    private final UserService userService;

    public ChannelUserRepository(Factory factory, UserService userService) {
        this.factory = factory;
        this.userService = userService;
    }

    MessagingUser load(String username) {
        UserDTO user = userService.load(username);
        return factory.toDomain(user);
    }

    MessagingUser current() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return load(authentication.getName());
    }
}
