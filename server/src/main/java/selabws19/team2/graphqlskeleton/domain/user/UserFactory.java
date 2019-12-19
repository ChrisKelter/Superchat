package selabws19.team2.graphqlskeleton.domain.user;

import selabws19.team2.graphqlskeleton.domain.ModelFactory;

import java.util.List;

class UserFactory extends ModelFactory {
    public static UserDTO createUserDTO(User user) {
        return create(user, UserDTO.class);
    }

    public static List<UserDTO> createUserDTO(List<User> users) {
        return createList(users, UserDTO.class);
    }

    public User createUserEntity(UserDTO userDTO) {
        return create(userDTO, User.class);
    }
}
