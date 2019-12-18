package selabws19.team2.graphqlskeleton.domain.messaging;

import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.domain.ModelFactory;
import selabws19.team2.graphqlskeleton.domain.user.UserDTO;
import selabws19.team2.graphqlskeleton.domain.user.UserService;

import java.util.Set;
import java.util.stream.Collectors;

@Component
class UserFactory extends ModelFactory {

    private final UserService userService;

    public UserFactory(UserService userService) {
        this.userService = userService;
    }

    public UserDTO createDTO(MessagingUser user){
        return userService.load(user.getUsername());
    }

    public Set<UserDTO> createDTOSet(Set<MessagingUser> users) {
        return users.stream().map(this::createDTO).collect(Collectors.toSet());
    }
}
