import {Injectable} from '@angular/core';
import {Apollo} from 'apollo-angular';
import {Observable, pipe} from 'rxjs';
import {Message} from './message';
import {map} from 'rxjs/operators';
import {
  AllMessages,
  CreateMessage,
  getAllMessages,
  createMessage,
  UpdateMessage,
  updateMessage
} from './message.queries';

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

  public editMessage(message: Message) {
    return this.apollo.mutate<UpdateMessage>({
      mutation: updateMessage,
      variables: {message}
    }).pipe(map(res => res.data.updateMessage));
  }
}

