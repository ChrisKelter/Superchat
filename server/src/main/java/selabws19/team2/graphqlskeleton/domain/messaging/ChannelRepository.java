package selabws19.team2.graphqlskeleton.domain.messaging;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Set;

public interface ChannelRepository extends JpaRepository<Channel, Integer> {
    Set<Channel> findInvitationsByInvitedContains(MessagingUser invited);
}
