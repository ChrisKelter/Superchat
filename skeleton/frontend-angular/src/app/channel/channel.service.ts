import {Injectable} from '@angular/core';
import {Apollo} from 'apollo-angular';
import {Observable} from 'rxjs';
import {Channel} from './Channel';
import {map} from 'rxjs/operators';
import {AllChannels, CreateChannel, createChannel, getAllChannels} from './channel.queries';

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
}

