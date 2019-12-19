package selabws19.team2.graphqlskeleton.domain.messaging;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Set;

/**
 * Repository for Channels to access database
 *
 * @author Oskar neuhuber
 */
interface ChannelRepository extends JpaRepository<Channel, Integer> {
    Set<Channel> findInvitationsByInvitedContains(MessagingUser invited);
}
