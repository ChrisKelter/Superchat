package selabws19.team2.graphqlskeleton.data.log;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import selabws19.team2.graphqlskeleton.data.user.User;

import java.io.Serializable;

/**
 * Service class for the Log.
 *
 * @author Lukas Dötlinger
 */
@Service
public class LogService implements Serializable {

    @Autowired
    private LogRepository logRepository;


    public void log(User user, LogEvent event, String message) {
        Log newEntry = new Log();
        newEntry.setUser(user);
        newEntry.setEvent(event);
        newEntry.setLogMessage(message);
        logRepository.save(newEntry);
    }
}
