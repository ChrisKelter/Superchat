package selabws19.team2.graphqlskeleton.infrastructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import selabws19.team2.graphqlskeleton.infrastructure.model.Channel;
import selabws19.team2.graphqlskeleton.infrastructure.model.User;

import java.util.Set;

public interface ChannelJpaRepository extends JpaRepository<Channel, Integer> {
    Channel findFirstByName(String name);
    boolean existsByName(String name);

    Set<Channel> findInvitationsByInvitedContains(User invited);

}
