import {Injectable} from '@angular/core';
import {Apollo} from 'apollo-angular';
import {Observable} from 'rxjs';
import {Channel, Message} from './Channel';
import {map} from 'rxjs/operators';
import {
  AllChannels,
  CreateChannel,
  createChannel,
  DeleteChannel,
  deleteChannel,
  getAllChannels,
  updateChannel,
  UpdateChannel,
  AllMessagesFromChannel,
  getAllMessagesFromChannel,
  MessageForChannel,
  createMessageForChannel,
} from './channel.queries';

@Injectable({
  providedIn: 'root'
})
export class ChannelService {


  constructor(private apollo: Apollo) {
  }

  public getAll(): Observable<Channel[]> {
    return this.apollo.query<AllChannels>({
      query: getAllChannels
    }).pipe(
      map(result => result.data.allChannels)
    );
  }

  public addChannel(channel: Channel) {
    return this.apollo.mutate<CreateChannel>({
      mutation: createChannel,
      variables: {channel}
    }).pipe(map(res => res.data.createChannel));
  }

  public delete(id: number) {
    return this.apollo.mutate<DeleteChannel>({
      mutation: deleteChannel,
      variables: {id}
    }).pipe(map(res => res.data.deleteChannel));
  }

  editChannel(channel: Channel) {
    return this.apollo.mutate<UpdateChannel>({
      mutation: updateChannel,
      variables: {channel}
    }).pipe(map(res => res.data.updateChannel));
  }

  public getAllMessagesFromChannel(id: number): Observable<Message[]> {
    return this.apollo.query<AllMessagesFromChannel>({
      query: getAllMessagesFromChannel,
      variables: {id}
    }).pipe(map(result => result.data.allMessagesFromChannel));
  }

  public sendMessage(message: Message, id: number) {
    return this.apollo.mutate<MessageForChannel>({
      mutation: createMessageForChannel,
      variables: {message, id}
    }).pipe(map(result => result.data.messageForChannel));
  }
}

