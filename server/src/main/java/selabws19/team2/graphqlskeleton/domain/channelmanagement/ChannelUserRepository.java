package selabws19.team2.graphqlskeleton.domain.channelmanagement;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Repository;
import selabws19.team2.graphqlskeleton.domain.ModelFactory;
import selabws19.team2.graphqlskeleton.domain2.user.User;
import selabws19.team2.graphqlskeleton.domain2.user.UserRepository;

@Repository
class ChannelUserRepository {

    private final ModelFactory modelFactory;
    private final UserRepository userJpaRepository;

    public ChannelUserRepository(UserRepository userJpaRepository, ModelFactory modelFactory) {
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
