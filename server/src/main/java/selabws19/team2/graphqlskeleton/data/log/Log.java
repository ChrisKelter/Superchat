package selabws19.team2.graphqlskeleton.data.log;

import java.util.Date;

/**
 * POJO for a Log-Entry, to be used outside the Log-Domain.
 *
 * @author Lukas Dötlinger
 */
public class Log {

    private LogEvent event;
    private String message;
    private Date timestamp;

    public Log(String message, Date timestamp, LogEvent event) {
        this.event     = event;
        this.message   = message;
        this.timestamp = timestamp;
    }

    public String getMessage() {
        return message;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    public LogEvent getEvent() {
        return event;
    }
}
