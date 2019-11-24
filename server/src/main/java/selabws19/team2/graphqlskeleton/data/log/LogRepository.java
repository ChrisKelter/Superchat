package selabws19.team2.graphqlskeleton.data.log;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;

/**
 * JpaRepository for the Log object.
 *
 * @author Lukas Dötlinger
 */
public interface LogRepository extends JpaRepository<Log, Long> {

    Log findLogById(Long id);
    Collection<Log> findLogsByEvent(LogEvent event);
}
