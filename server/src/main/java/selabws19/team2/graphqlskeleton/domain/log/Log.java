package selabws19.team2.graphqlskeleton.domain.log;

import java.util.Date;

/**
 * POJO for a Log-Entry, to be used outside the Log-Domain.
 *
 * @author Lukas Dötlinger
 */
public class Log {

    private LogEvent event;
    private String message;
    private String timestamp;

    public Log(String message, Date timestamp, LogEvent event) {
        this.event     = event;
        this.message   = message;
        this.timestamp = timestamp.toString();
    }

    public String getMessage() {
        return message;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public LogEvent getEvent() {
        return event;
    }
}
