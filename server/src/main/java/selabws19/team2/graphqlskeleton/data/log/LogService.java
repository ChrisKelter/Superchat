package selabws19.team2.graphqlskeleton.data.log;


import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import selabws19.team2.graphqlskeleton.domain.user.UserService;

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

    private final UserService userService;

    public LogService(LogRepository logRepository, UserService userService) {
        this.logRepository = logRepository;
        this.userService = userService;
    }


    public void log(String username, LogEvent event, String message) {
        String user = userService.load(username).username;
        LogEntity newEntry = new LogEntity();
        newEntry.setUser(user);
        newEntry.setEvent(event);
        newEntry.setLogMessage(message);
        logRepository.save(newEntry);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    public Collection<Log> getAllLogs() {
        return logRepository.findAll().stream()
                .map(logEntity -> new Log(
                        logEntity.getUser()+" "+logEntity.getLogMessage(),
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
}
