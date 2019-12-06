package selabws19.team2.graphqlskeleton.domain.authentication.data.repository;

import org.springframework.stereotype.Repository;
import selabws19.team2.graphqlskeleton.domain.ModelFactory;
import selabws19.team2.graphqlskeleton.domain.authentication.data.model.AuthUser;
import selabws19.team2.graphqlskeleton.infrastructure.model.User;
import selabws19.team2.graphqlskeleton.infrastructure.repository.UserJpaRepository;

@Repository
public class AuthUserRepository {
    private final UserJpaRepository userJpaRepository;

    private final ModelFactory modelFactory;

    public AuthUserRepository(UserJpaRepository userJpaRepository, ModelFactory modelFactory) {
        this.userJpaRepository = userJpaRepository;
        this.modelFactory = modelFactory;
    }

    public AuthUser load(String username) {
        User infUser = userJpaRepository.findFirstByUsername(username);
        return modelFactory.create(infUser, AuthUser.class);
    }
}
