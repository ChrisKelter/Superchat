import {Injectable} from '@angular/core';
import {Apollo} from 'apollo-angular';
import {Observable} from 'rxjs';
import {Channel} from './Channel';
import {map} from 'rxjs/operators';
import {
  AllChannels,
  ChannelById,
  CreateChannel,
  createChannel,
  DeleteChannel,
  deleteChannel,
  getAllChannels,
  getChannelById,
  updateChannel,
  UpdateChannel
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

  public getById(id: number) {
    return  this.apollo.query<ChannelById>({
      query: getChannelById,
      variables: {id}
    }).pipe(
      map(result => result.data.channelById)
    );
  }
}

