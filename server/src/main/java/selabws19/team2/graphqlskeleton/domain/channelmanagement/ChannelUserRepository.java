package selabws19.team2.graphqlskeleton.domain.channelmanagement;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Repository;
import selabws19.team2.graphqlskeleton.domain.ModelFactory;
import selabws19.team2.graphqlskeleton.infrastructure.model.User;
import selabws19.team2.graphqlskeleton.infrastructure.repository.UserJpaRepository;

@Repository
public
class ChannelUserRepository {

    private final ModelFactory modelFactory;
    private final UserJpaRepository userJpaRepository;

    public ChannelUserRepository(UserJpaRepository userJpaRepository, ModelFactory modelFactory) {
        this.userJpaRepository = userJpaRepository;
        this.modelFactory = modelFactory;
    }

    ChannelUser load(String username) {
        User user = userJpaRepository.findFirstByUsername(username);
        return modelFactory.create(user, ChannelUser.class);
    }

    ChannelUser current() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return load(authentication.getName());
    }

}
