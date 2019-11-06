import {Channel} from './Channel';
import gql from 'graphql-tag';

export interface AllChannels {
  allChannels: Channel[];
}

export const getAllChannels = gql`
  query allChannels{
    allChannels{
      name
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
      creator{
        username
      }
    }
  }
`;
