import gql from 'graphql-tag';
import {Log} from './log';

export interface AllLogs {
  allLogs: Log[];
}

export const allLogs = gql`
        query allLogs {
          allLogs {
            event
            message
            timestamp
          }
        }
    `;
