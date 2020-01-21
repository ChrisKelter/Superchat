package selabws19.team2.graphqlskeleton.domain.messaging;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository for MessagingChannels to access database
 *
 * @author Oskar neuhuber
 */
interface MessagingChannelRepository extends JpaRepository<MessagingChannel, Integer> {

}
