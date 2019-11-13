import {Injectable} from '@angular/core';
import {Apollo} from 'apollo-angular';
import {Observable} from 'rxjs';
import {Message} from './message';
import {map} from 'rxjs/operators';
import {AllMessages, CreateMessage, getAllMessages, createMessage} from './message.queries';

@Injectable({
  providedIn: 'root'
})
export class MessageService {
  constructor(private apollo: Apollo) {}

  public getAllMessages(): Observable<Message[]> {
    return this.apollo.query<AllMessages>({
      query: getAllMessages
    }).pipe(
      map(result => result.data.allMessages)
    );
  }

  public createMessage(message: Message) {
    return this.apollo.mutate<CreateMessage>({
      mutation: createMessage,
      variables: {message}
    }).pipe(map(res => res.data.createMessage));
  }
}

