package selabws19.team2.graphqlskeleton.domain.user;

import selabws19.team2.graphqlskeleton.domain.ModelFactory;

import java.util.List;

/**
 * Factory for converting {@link User} to {@link UserDTO} and back
 * @author Christopher Kelter
 * @version  1.0
 */
class UserFactory extends ModelFactory {
    /**
     * Converts a {@link User} to {@link UserDTO}
     * @param user to convert
     * @return {@link UserDTO}
     */
    public static UserDTO createUserDTO(User user) {
        return create(user, UserDTO.class);
    }

    /**
     * Converts a List of {@link User} to a list of {@link UserDTO}
     * @param users to convert
     * @return List of {@link UserDTO}
     */
    public static List<UserDTO> createUserDTO(List<User> users) {
        return createList(users, UserDTO.class);
    }

    /**
     * Converts a {@link UserDTO} to {@link User}
     * @param userDTO to convert
     * @return {@link User}
     */
    public User createUserEntity(UserDTO userDTO) {
        return create(userDTO, User.class);
    }
}
