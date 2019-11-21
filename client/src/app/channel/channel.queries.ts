import {Channel, Message} from './Channel';
import gql from 'graphql-tag';

export interface AllChannels {
  allChannels: Channel[];
}

export const getAllChannels = gql`
  query allChannels{
    allChannels{
      id
      name
      isPublic
      users {
        username
      }
      creator{
        username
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
    mutation messageForChannel($message:MessageInput, $id:ID){
        messageForChannel(input:$message,id:$id){
            id
            text
            timestamp
            creator {
                username
            }
        }
    }
`;

