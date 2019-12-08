import { Injectable } from '@angular/core';
import { Apollo } from 'apollo-angular';
import { Observable } from 'rxjs';
import { Log } from './log';
import { allLogs, AllLogs } from './log.queries';
import { map } from 'rxjs/operators';

/**
 * Services for sending requests to retrieve logs
 * @author Lukas Dötlinger
 */
@Injectable({
  providedIn: 'root'
})
export class LogService {
  constructor(private apollo: Apollo) {}

  /**
   * Retrieve all logs
   * @return Observable<Log[]>
   */
  public getAllUsers(): Observable<Log[]> {
    return this.apollo
      .query<AllLogs>({
        query: allLogs,
      })
      .pipe(
        map(result => {
          return Object.assign([new Log()], result.data.allLogs);
        })
      );
  }
}
