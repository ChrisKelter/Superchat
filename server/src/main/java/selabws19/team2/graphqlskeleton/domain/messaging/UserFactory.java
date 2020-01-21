package selabws19.team2.graphqlskeleton.domain.messaging;

import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.domain.ModelFactory;
import selabws19.team2.graphqlskeleton.domain.user.UserDTO;
import selabws19.team2.graphqlskeleton.domain.user.UserService;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * Factory to transform User from Domain to Application Objects
 *
 * @author Oskar Neuhuber
 */
@Component
class UserFactory extends ModelFactory {

    private final UserService userService;

    public UserFactory(UserService userService) {
        this.userService = userService;
    }

    public UserDTO createDTO(MessagingUser user) {
        UserDTO userDTO = userService.load(user.getUsername());
        if(userDTO==null){
            userDTO = new UserDTO();
            userDTO.username = "DELETED USER";
        }
        return userDTO;
    }

    public Set<UserDTO> createDTOSet(Set<MessagingUser> users) {
        return users.stream().map(this::createDTO).collect(Collectors.toSet());
    }

    public Set<MessagingUser> createDomainSet(Set<UserDTO> userDTOList) {
        return createSet(userDTOList, MessagingUser.class);
    }
}
