package selabws19.team2.graphqlskeleton.data.channel;

import org.springframework.data.jpa.repository.JpaRepository;
import selabws19.team2.graphqlskeleton.infrastructure.model.User;

import java.util.Set;

public interface ChannelRepository extends JpaRepository<Channel, Integer> {
    Channel findFirstByName(String name);
    boolean existsByName(String name);

    Set<Channel> findInvitationsByInvitedContains(User invited);

}
