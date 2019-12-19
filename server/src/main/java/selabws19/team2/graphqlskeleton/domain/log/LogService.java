package selabws19.team2.graphqlskeleton.data.log;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import selabws19.team2.graphqlskeleton.data.user.User;
import selabws19.team2.graphqlskeleton.data.user.UserService;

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

    @Autowired
    private LogRepository logRepository;

    @Autowired
    private UserService userService;


    public void log(String username, LogEvent event, String message) {
        User user = userService.load(username);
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
                        logEntity.getUser().getUsername()+" "+logEntity.getLogMessage(),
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
