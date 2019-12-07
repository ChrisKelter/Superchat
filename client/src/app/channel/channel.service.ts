import {Injectable} from '@angular/core';
import {Apollo} from 'apollo-angular';
import {Observable} from 'rxjs';
import {Channel} from './Channel';
import {map} from 'rxjs/operators';
import {
  addSubChannel,
  AddSubChannel,
  AllChannels,
  ChannelById,
  CreateChannel,
  createChannel,
  DeleteChannel,
  deleteChannel,
  getAllChannels,
  getChannelById, Invitation, invitations,
  InvitationSubscription,
  invitationSubscription,
  InviteUsers,
  inviteUsers,
  JoinChannel,
  joinMutation,
  updateChannel,
  UpdateChannel
} from './channel.queries';
import {User} from '../data/user/user';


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
    return this.apollo.query<ChannelById>({
      query: getChannelById,
      variables: {id}
    }).pipe(
      map(result => result.data.channelById)
    );
  }

  public invite(channelId, users: User[]) {
    return this.apollo.mutate<InviteUsers>({
      mutation: inviteUsers,
      variables: {channelId, users}
    }).pipe(
      map(result => result.data.inviteUsers)
    );
  }

  public getInvitations(){
    return this.apollo.query<Invitation>({
      query: invitations
    }).pipe(map(res =>{
      return res.data.invitations;
    }));
  }

  public getInvitationsSubscription() {
    return this.apollo.subscribe<InvitationSubscription>({
      query: invitationSubscription,
    }).pipe(map(result => {
      return result.data.invitations;
    }));
  }

  public joinChannel(channel: Channel) {
    const id = channel.id;
    return this.apollo.mutate<JoinChannel>({
      mutation: joinMutation,
      variables: {id}
    }).pipe(map(result => {
      return result.data.joinChannel;
    }));
  }


  addSubChannel(channelId: number, name: string) {
    return this.apollo.mutate<AddSubChannel>({
      mutation: addSubChannel,
      variables:{channelId, name}
    }).pipe(map(result=>{
      return result.data.addSubChannel;
    }))
  }
}

