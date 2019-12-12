import {Channel, Message} from './Channel';
import gql from 'graphql-tag';

export interface AllChannels {
  allChannels: Channel[];
}

const fullUser = `
  username
  firstName
  lastName`;

export const getAllChannels = gql(`
  query allChannels{
    allChannels{
      id
      name
      isPublic
      creator{`
  + fullUser + `
      }
    }
  }
`);

export interface ChannelById {
  channelById: Channel;
}

export const getChannelById = gql(`
  query channelById($id:ID){
    channelById(id:$id){
      id
      name
      isPublic
      users {` + fullUser + `}
      invited{` + fullUser + `}
      moderators{` + fullUser + `}
      creator{` + fullUser + `}
    }
  }
`);

export interface CreateChannel {
  createChannel: Channel;
}

export const createChannel = gql`
  mutation createChannel($channel:ChannelInput){
    createChannel(input:$channel){
      name
      isPublic
      creator{
        username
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
    }
  }
`;

export interface InviteUsers {
  inviteUsers: boolean;
}

export const inviteUsers = gql`
  mutation inviteUsers($channelId:ID!,$usernames:[ID]){
    inviteUsers(channelId:$channelId, usernames:$usernames)
  }
`;

export interface InvitationSubscription {
  invitations: [Channel];
}

export const invitationSubscription = gql`
  subscription invitations{
    invitations{
      id
      name
    }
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
      }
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
            }
        }
    }
`;


export interface MessageForChannel {
  messageForChannel: Message;
}

export const createMessageForChannel = gql`
    mutation createMessage($message:MessageInput, $id:ID){
        createMessage(input:$message, id:$id){
          id
          text
          timestamp
          creator{
            username
          }
        }
    }
`;

