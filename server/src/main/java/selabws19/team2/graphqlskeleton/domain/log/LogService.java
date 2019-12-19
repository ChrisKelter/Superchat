package selabws19.team2.graphqlskeleton.domain.log;


import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.io.Serializable;
import java.util.Collection;
import java.util.Comparator;
import java.util.stream.Collectors;

/**
 * Service class for the Log.
 *
 * @author Lukas Dötlinger
 */
@Service
public class LogService implements Serializable {

    private final LogRepository logRepository;

    public LogService(LogRepository logRepository) {
        this.logRepository = logRepository;
    }


    public void log(String username, LogEvent event, String message) {
        LogEntity newEntry = new LogEntity();
        newEntry.setUsername(username);
        newEntry.setEvent(event);
        newEntry.setLogMessage(message);
        logRepository.save(newEntry);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    public Collection<Log> getAllLogs() {
        return logRepository.findAll().stream()
                .map(logEntity -> new Log(
                        logEntity.getUsername()+" "+logEntity.getLogMessage(),
                        logEntity.getDate(),
                        logEntity.getEvent()))
                .sorted(Comparator.comparing(Log::getTimestamp).reversed())
                .collect(Collectors.toList());
    }

    @PreAuthorize("hasAnyAuthority('ADMIN')")
    public Collection<Log> getLogsByEvent(LogEvent event) {
        return getAllLogs().stream()
                .filter(log -> log.getEvent().equals(event))
                .collect(Collectors.toList());
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    public Collection<Log> getLogsByUsername(String username) {
        return logRepository.findLogEntitiesByUsername(username).stream()
                .map(logEntity -> new Log(
                        logEntity.getUsername()+" "+logEntity.getLogMessage(),
                        logEntity.getDate(),
                        logEntity.getEvent()))
                .sorted(Comparator.comparing(Log::getTimestamp).reversed())
                .collect(Collectors.toList());
    }
}
