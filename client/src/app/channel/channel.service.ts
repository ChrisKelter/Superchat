import {Injectable} from '@angular/core';
import {Apollo} from 'apollo-angular';
import {Observable} from 'rxjs';
import {Channel, Message} from './Channel';
import {map} from 'rxjs/operators';
import {
  addModerators,
  AddModerators,
  addSubChannel,
  AddSubChannel,
  AllChannels,
  AllMessagesFromChannel,
  AllTags,
  ChannelById,
  ChannelSubscription,
  channelSubscription,
  CreateChannel,
  createChannel,
  createMessageForChannel,
  DeleteChannel,
  deleteChannel,
  getAllChannels,
  getAllMessagesFromChannel,
  getAllTags,
  getChannelById,
  Invitation,
  invitations,
  InvitationSubscription,
  invitationSubscription,
  InviteUsers,
  inviteUsers,
  JoinChannel,
  joinMutation,
  MessageForChannel,
  MessageSubscription,
  messageSubscription,
  RemoveInvitation,
  removeInvitation,
  removeModerators,
  RemoveModerators,
  RemoveUsers,
  removeUsers,
  unInviteUsers,
  UnInviteUsers,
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

  public getAllMessagesFromChannel(id: number): Observable<Message[]> {
    return this.apollo.query<AllMessagesFromChannel>({
      query: getAllMessagesFromChannel,
      variables: {id}
    }).pipe(map(result => result.data.allMessagesFromChannel));
  }

  public sendMessage(message: Message, id: number, attachment: File) {
    return this.apollo.mutate<MessageForChannel>({
      mutation: createMessageForChannel,
      variables: {message, id, attachment}
    }).pipe(map(result => result.data.messageForChannel));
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
    users = this.onlyUsername(users);
    return this.apollo.mutate<InviteUsers>({
      mutation: inviteUsers,
      variables: {channelId, users}
    }).pipe(
      map(result => result.data.inviteUsers)
    );
  }

  public unInvite(channelId, users: User[]) {
    users = this.onlyUsername(users);
    return this.apollo.mutate<UnInviteUsers>({
      mutation: unInviteUsers,
      variables: {channelId, users}
    }).pipe(
      map(result => result.data.unInviteUsers)
    );
  }

  removeInvitation(channelId) {
    return this.apollo.mutate<RemoveInvitation>({
      mutation: removeInvitation,
      variables: {channelId}
    }).pipe(
      map(result => result.data.removeInvitation)
    );
  }

  public addModerators(channelId, users: User[]) {
    users = this.onlyUsername(users);
    return this.apollo.mutate<AddModerators>({
      mutation: addModerators,
      variables: {channelId, users}
    }).pipe(
      map(result => result.data.addModerators)
    );
  }

  public removeModerators(channelId, users: User[]) {
    users = this.onlyUsername(users);
    return this.apollo.mutate<RemoveModerators>({
      mutation: removeModerators,
      variables: {channelId, users}
    }).pipe(
      map(result => result.data.removeModerators)
    );
  }

  removeUsers(channelId, users: User[]) {
    users = this.onlyUsername(users);
    return this.apollo.mutate<RemoveUsers>({
      mutation: removeUsers,
      variables: {channelId, users}
    }).pipe(
      map(result => result.data.removeUsers)
    );
  }

  public getInvitations() {
    return this.apollo.query<Invitation>({
      query: invitations
    }).pipe(map(res => {
      return res.data.invitations;
    }));
  }

  public getInvitationSubscription() {
    return this.apollo.subscribe<InvitationSubscription>({
      query: invitationSubscription,
    }).pipe(map(result => {
      return result.data.invitationSubscription;
    }));
  }

  public getChannelSubscription() {
    return this.apollo.subscribe<ChannelSubscription>({
      query: channelSubscription,
    }).pipe(map(result => {
      return result.data.channelSubscription;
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

  public getMessages(channelId: number) {
    return this.apollo.subscribe<MessageSubscription>({
      query: messageSubscription,
      variables: {channelId}
    }).pipe(map(result => {
      return result.data.messages;
    }));
  }


  addSubChannel(channelId: number, name: string) {
    return this.apollo.mutate<AddSubChannel>({
      mutation: addSubChannel,
      variables: {channelId, name}
    }).pipe(map(result => {
      return result.data.addSubChannel;
    }));
  }


  private onlyUsername(users: User[]) {
    return users.map(u => {
      let user = new User;
      user.username = u.username;
      return user;
    });
  }

  public getAllTags() {
    return this.apollo.query<AllTags>({
      query: getAllTags,
    }).pipe(map(result => result.data.allTags));
  }
}

