import gql from 'graphql-tag';
import {AuthData} from './AuthData';

export interface Login {
  login: AuthData;
}

export const login = gql`
           mutation login($username:String!, $password:String!){
              login(username: $username, password: $password) {
                success
                accessToken
                refreshToken
              }
            }
      `;

export interface RefreshAccessToken {
  refreshAccessToken: AuthData;
}

export const refreshAccessToken = gql`
      mutation refreshAccessToken($refreshToken:String!){
        refreshAccessToken(refreshToken: $refreshToken) {
          success
          accessToken
          refreshToken
        }
      }
    `;

