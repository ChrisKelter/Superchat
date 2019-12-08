/**
 * Model to describe a log entry.
 * @author Lukas Dötlinger
 */

export class Log {
  message: string;
  timestamp: string;
  event: LogEvent;
}

export enum LogEvent {
  LOGIN = 'LOGIN',
  LOGOUT = 'LOGOUT',
  MESSAGE_DELETE = 'MESSAGE_DELETE',
  CHANNEL_DELETE = 'CHANNEL_DELETE'
}
