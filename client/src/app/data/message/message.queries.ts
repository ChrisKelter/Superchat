import {Message} from './message';
import gql from 'graphql-tag';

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
