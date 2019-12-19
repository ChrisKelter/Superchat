package selabws19.team2.graphqlskeleton.domain.log;

import javax.persistence.*;
import java.util.Date;

/**
 * Entity representing a log entry.
 * 
 * @author Lukas Dötlinger
 */
@Entity
@Table(name = "log")
class LogEntity {

  @Id
  @GeneratedValue
  private Long id;

  @Enumerated(EnumType.STRING)
  private LogEvent event;

  @Column(nullable = false)
  private String username;

  @Temporal(TemporalType.TIMESTAMP)
  private Date create_date;

  private String logMessage;

  public LogEntity() {
    this.create_date = new Date();
  }

  public LogEvent getEvent() {
    return event;
  }

  public Long getId() {
    return id;
  }

  public void setEvent(LogEvent event) {
    this.event = event;
  }

  public String getUsername() {
    return username;
  }

  public void setUsername(String user) {
    this.username = user;
  }

  public String getLogMessage() {
    return logMessage;
  }

  public void setLogMessage(String logMessage) {
    this.logMessage = logMessage;
  }

  public Date getDate() {
    return create_date;
  }

  public void setDate(Date date) {
    this.create_date = date;
  }
}
