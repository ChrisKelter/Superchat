package selabws19.team2.graphqlskeleton.domain.messaging;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository for SubChannels to access database
 *
 * @author Oskar neuhuber
 */
public interface SubChannelRepository extends JpaRepository<SubChannel, Integer> {
}
