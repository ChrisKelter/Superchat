import {Message} from './message';
import gql from 'graphql-tag';
import {Channel} from "../../channel/Channel";

export interface AllMessages {
  allMessages: Message[];
}

export const getAllMessages = gql`
    query allMessages{
        allMessages{
            id
            text
            timestamp
            creator{
                username
                avatar
            }
        }
    }
`;

export interface CreateMessage {
  createMessage: Message;
}

export const createMessage = gql`
    mutation createChannel($message:MessageInput){
        createMessage(input:$message){
            text
            creator{
                username
            }
        }
    }
`;

export interface UpdateMessage {
  updateMessage: Message;
}

export const updateMessage = gql`
    mutation updateMessage($message:MessageInput){
        updateMessage(input:$message){
            id
            text
            timestamp
            creator{
                username
            }
        }
    }
`;

export interface DeleteMessage {
  deleteMessage: boolean;
}

export const deleteMessage = gql`
    mutation deleteMessage($id:ID){
        deleteMessage(id:$id)
    }
`;

export interface GetAllUnreadMessagesFromUser {
  getAllUnreadMessagesFromUser: Message[];
}

export const getAllUnreadMessagesFromUser = gql`
  query getAllUnreadMessagesFromUser($user: UserInput){
    getAllUnreadMessagesFromUser(user:$user){
      id
      text
      timestamp
      creator{
        username
        avatar
      }
    }
  }
`;
