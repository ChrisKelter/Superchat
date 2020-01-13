package selabws19.team2.graphqlskeleton.domain.log;

/**
 * Enum to represent the different events that can trigger the log.
 *
 * @author Lukas Dötlinger
 */
public enum LogEvent {
  LOGIN,
  LOGOUT,
  MESSAGE_DELETE,
  CHANNEL_DELETE,
  PASSWORD_RESET,
  USER_DELETE
}