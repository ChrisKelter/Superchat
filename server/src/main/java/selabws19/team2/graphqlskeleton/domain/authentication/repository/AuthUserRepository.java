package selabws19.team2.graphqlskeleton.domain.authentication.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import selabws19.team2.graphqlskeleton.domain.authentication.factory.UserFactory;
import selabws19.team2.graphqlskeleton.domain.authentication.model.AuthUser;
import selabws19.team2.graphqlskeleton.infrastructure.model.User;
import selabws19.team2.graphqlskeleton.infrastructure.repository.UserJpaRepository;

@Repository
public class AuthUserRepository {
    @Autowired
    private UserJpaRepository userJpaRepository;

    @Autowired
    private UserFactory userFactory;

    public AuthUser load(String username) {
        User infUser = userJpaRepository.findFirstByUsername(username);
        return userFactory.createAuthUser(infUser);
    }
}
