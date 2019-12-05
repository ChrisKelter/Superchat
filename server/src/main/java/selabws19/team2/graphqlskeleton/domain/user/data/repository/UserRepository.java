package selabws19.team2.graphqlskeleton.domain.user.data.repository;

import org.springframework.stereotype.Repository;
import selabws19.team2.graphqlskeleton.domain.ModelFactory;
import selabws19.team2.graphqlskeleton.domain.user.data.model.UserDomain;
import selabws19.team2.graphqlskeleton.infrastructure.model.User;
import selabws19.team2.graphqlskeleton.infrastructure.repository.UserJpaRepository;

import java.util.List;

/**
 * UserRepository for accessing and manipulating user data.
 * @author Christopher Kelter
 */
@Repository
public class UserRepository {
    private final UserJpaRepository userJpaRepository;
    private final ModelFactory modelFactory;

    public UserRepository(
            UserJpaRepository userJpaRepository,
            ModelFactory modelFactory) {
        this.userJpaRepository = userJpaRepository;
        this.modelFactory = modelFactory;
    }

    public UserDomain load(String username) {
        User userInf = userJpaRepository.findFirstByUsername(username);
        return modelFactory.create(userInf, UserDomain.class);
    }

    public List<UserDomain> loadAll() {
        List<User> usersInf = userJpaRepository.findAll();
        return modelFactory.createList(usersInf, UserDomain.class);
    }

    public UserDomain save(UserDomain userDomain) {
        User infUser = modelFactory.create(userDomain, User.class);
        infUser = userJpaRepository.save(infUser);
        return modelFactory.create(infUser, UserDomain.class);
    }

    public void delete(UserDomain userDomain) {
        User infUser = modelFactory.create(userDomain, User.class);
        userJpaRepository.delete(infUser);
    }

    public boolean existsByUsername(String username) {
        return userJpaRepository.existsByUsername(username);
    }
}
