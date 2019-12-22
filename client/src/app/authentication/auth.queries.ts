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

export const initPasswordReset = gql`
  mutation initResetPassword($username:String!, $captchaToken:String!) {
    initResetPassword(username: $username, captchaToken: $captchaToken)
  }
`;

export interface InitPasswordReset {
  initResetPassword: boolean;
}

export const resetPasswordTokenExists = gql`
  mutation resetPasswordTokenExists($token:String!) {
    resetPasswordTokenExists(token: $token)
  }
`;

export interface ResetPasswordTokenExists {
  resetPasswordTokenExists: boolean;
}

export const resetPassword = gql`
  mutation resetPassword($password:String, $token:String!) {
    resetPassword(password: $password, token: $token)
  }
`;

export interface ResetPassword {
  resetPassword: boolean;
}

