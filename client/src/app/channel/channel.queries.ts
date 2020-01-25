import {Channel, Message} from './Channel';
import gql from 'graphql-tag';
import {Tag} from "../tags/Tag";

export interface AllChannels {
  allChannels: Channel[];
}


export const getAllChannels = gql`
  query allChannels{
    allChannels{
      id
      name
      isPublic
      isBlocked
      creator{
        username
        firstName
        lastName
      }
      subChannels{
        id
        name
      }
    }
  }
`;

export interface ChannelById {
  channelById: Channel;
}

export const getChannelById = gql`
  query channelById($id:ID){
    channelById(id:$id){
      id
      name
      isPublic
      isBlocked
      users {username, firstName, lastName, avatar}
      invited{username, firstName, lastName}
      moderators{username, firstName, lastName}
      creator{username}
      subChannels{
        id
        name
      }
    }
  }
`;

export interface CreateChannel {
  createChannel: Channel;
}

export const createChannel = gql`
  mutation createChannel($channel:ChannelInput){
    createChannel(input:$channel){
      name
      isPublic
      isBlocked
      creator{
        username
        firstName
        lastName
      }
    }
  }
`;

export interface DeleteChannel {
  deleteChannel: boolean;
}

export const deleteChannel = gql`
  mutation deleteChannel($id:ID){
    deleteChannel(id:$id)
  }
`;

export interface UpdateChannel {
  updateChannel: Channel;
}

export const updateChannel = gql`
  mutation updateChannel($channel:ChannelInput){
    updateChannel(input:$channel){
      id
      name
      isPublic
      isBlocked
    }
  }
`;

export interface InviteUsers {
  inviteUsers: boolean;
}

export const inviteUsers = gql`
  mutation inviteUsers($channelId:ID!,$users:[UserInput]){
    inviteUsers(channelId:$channelId, users:$users)
  }
`;

export interface UnInviteUsers {
  unInviteUsers: boolean;
}

export const unInviteUsers = gql`
  mutation unInviteUsers($channelId:ID!,$users:[UserInput]){
    unInviteUsers(channelId:$channelId, users:$users)
  }
`;

export interface RemoveInvitation {
  removeInvitation: boolean;
}

export const removeInvitation = gql`
  mutation removeInvitation($channelId:ID!){
    removeInvitation(channelId:$channelId)
  }
`;

export interface AddModerators {
  addModerators: boolean;
}

export const addModerators = gql`
  mutation addModerators($channelId:ID!,$users:[UserInput]){
    addModerators(channelId:$channelId, users:$users)
  }
`;

export interface RemoveModerators {
  removeModerators: boolean;
}

export const removeModerators = gql`
  mutation removeModerators($channelId:ID!,$users:[UserInput]){
    removeModerators(channelId:$channelId, users:$users)
  }
`;

export interface RemoveUsers {
  removeUsers: boolean;
}

export const removeUsers = gql`
  mutation removeUsers($channelId:ID!,$users:[UserInput]){
    removeUsers(channelId:$channelId, users:$users)
  }
`;

export interface Invitation {
  invitations: Channel[]
}

export const invitations = gql`
  query invitations{
    invitations{
      id
      name
    }
  }
`;

export interface InvitationSubscription {
  invitationSubscription: [Channel];
}

export const invitationSubscription = gql`
  subscription invitationSubscription{
    invitationSubscription{
      id
      name
    }
  }`;

export interface ChannelSubscription {
  channelSubscription: boolean;
}

export const channelSubscription = gql`
  subscription channelSubscription{
    channelSubscription
  }`;

export interface MessageSubscription {
  messages: [Message];
}

export const messageSubscription = gql`
  subscription messages($channelId:ID!){
    messages(id:$channelId){
      id
      text
      timestamp
      creator{
        username
          avatar
      }
      tags{
        id
        name
      }
      attachment
    }
  }`;


export interface JoinChannel {
  joinChannel: Channel;
}

export const joinMutation = gql`
  mutation joinChannel($id:ID!){
    joinChannel(id:$id){
      id
      name
    }
  }`;

export interface AddSubChannel {
  addSubChannel: Channel
}

export const addSubChannel = gql`
  mutation addSubChannel($channelId:ID!,$name:String!){
    addSubChannel(channelId:$channelId,name:$name){
      id,
      subChannels{
        id
        creator{
          username
        }
        name
      }
    }
  }`;

export interface AllMessagesFromChannel {
  allMessagesFromChannel: Message[];
}

export const getAllMessagesFromChannel = gql`
  query allMessagesFromChannel($id:ID){
    allMessagesFromChannel(id:$id){
      id
      text
      timestamp
      creator{
        username
          avatar
      }
        tags{
            id
            name
        }
        attachment
    }
  }
`;


export interface MessageForChannel {
  messageForChannel: Message;
}

export const createMessageForChannel = gql`
    mutation createMessage($message:MessageInput, $id:ID, $attachment: Upload){
        createMessage(input:$message, id:$id, attachment:$attachment){
            id
            text
            timestamp
            tags{
                id
                name
            }
            creator{
                username
            }
            attachment
        }
    }
`;

export interface AllTags {
  allTags: Tag[];
}

export const getAllTags = gql`
    query allTags{
        allTags{
            name
        }
    }
`;
