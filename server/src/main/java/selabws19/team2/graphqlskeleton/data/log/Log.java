package selabws19.team2.graphqlskeleton.data.log;

import selabws19.team2.graphqlskeleton.data.user.User;

import javax.persistence.*;

/**
 * Entity representing a log entry.
 * 
 * @author Lukas Dötlinger
 */
@Entity
public class Log {

  @Id
  private Long id;

  @Enumerated(EnumType.STRING)
  private LogEvent event;

  @ManyToOne(fetch = FetchType.EAGER)
  private User user;

  private String logMessage;

  public LogEvent getEvent() {
    return event;
  }

  public void setEvent(LogEvent event) {
    this.event = event;
  }

  public User getUser() {
    return user;
  }

  public void setUser(User user) {
    this.user = user;
  }

  public String getLogMessage() {
    return logMessage;
  }

  public void setLogMessage(String logMessage) {
    this.logMessage = logMessage;
  }
}