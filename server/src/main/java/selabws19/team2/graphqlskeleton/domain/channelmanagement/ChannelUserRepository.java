package selabws19.team2.graphqlskeleton.domain.channelmanagement;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Repository;
import selabws19.team2.graphqlskeleton.infrastructure.model.User;
import selabws19.team2.graphqlskeleton.infrastructure.repository.UserJpaRepository;

@Repository
class ChannelUserRepository {

    private final Factory factory;
    private final UserJpaRepository userJpaRepository;

    public ChannelUserRepository(UserJpaRepository userJpaRepository, Factory factory) {
        this.userJpaRepository = userJpaRepository;
        this.factory = factory;
    }

    ChannelUser load(String username) {
        User user = userJpaRepository.findFirstByUsername(username);
        return factory.toDomain(user);
    }

    ChannelUser current() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return load(authentication.getName());
    }

}
