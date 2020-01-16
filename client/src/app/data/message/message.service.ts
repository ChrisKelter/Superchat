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
  updateMessage,
  DeleteMessage,
  deleteMessage, GetAllUnreadMessagesFromUser, getAllUnreadMessagesFromUser
} from './message.queries';
import gql from "graphql-tag";
import {User} from "../user/user";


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

  public deleteMessageWithId(id: number) {
    return this.apollo.mutate<DeleteMessage>({
      mutation: deleteMessage,
      variables: {id}
    }).pipe(map(res => res.data.deleteMessage));
  }

  public getAllUnreadMessagesFromUser(user: User) {
    return this.apollo.query<GetAllUnreadMessagesFromUser>({
      query: getAllUnreadMessagesFromUser,
      variables: {user}
    }).pipe(map(res => res.data.getAllUnreadMessagesFromUser));
  }

}
