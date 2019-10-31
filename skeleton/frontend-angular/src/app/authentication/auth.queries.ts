import gql from 'graphql-tag';

export const login = gql`
           mutation login($username:String!, $password:String!){
              login(username: $username, password: $password) {
                success
                accessToken
                refreshToken
              }
            }
      `;

export const refreshAccessToken = gql`
      mutation refreshAccessToken($refreshToken:String!){
        refreshAccessToken(refreshToken: $refreshToken) {
          success
          accessToken
          refreshToken
        }
      }
    `;
