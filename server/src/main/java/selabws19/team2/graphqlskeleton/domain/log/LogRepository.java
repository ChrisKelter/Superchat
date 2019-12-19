package selabws19.team2.graphqlskeleton.domain.log;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;

/**
 * JpaRepository for the Log object.
 *
 * @author Lukas Dötlinger
 */
@Repository
interface LogRepository extends JpaRepository<LogEntity, Long> {

    Collection<LogEntity> findLogEntitiesByEvent(LogEvent event);

    Collection<LogEntity> findLogEntitiesByUsername(String username);
}
