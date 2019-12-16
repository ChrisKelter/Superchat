package selabws19.team2.graphqlskeleton.domain.messaging;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Set;

public interface ChannelJpaRepository extends JpaRepository<Channel, Integer> {
    Channel findFirstByName(String name);
    boolean existsByName(String name);
    Set<Channel> findInvitationsByInvitedContains(MessagingUser invited);
}
