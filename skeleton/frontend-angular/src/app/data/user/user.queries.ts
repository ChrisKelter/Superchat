import gql from 'graphql-tag';

export const authUser = gql`
      query authUser{
        authUser {
          username
          firstName
          lastName
          roles
          enabled
        }
      }
    `;

export const allUsers = gql`
      query allUsers{
        allUsers {
          username
          firstName
          lastName
          roles
          enabled
        }
      }
    `;

export const deleteUser = gql`
      mutation deleteUser($username:String!){
        deleteUser(username: $username)
      }
    `;

export const addUser = gql`
      mutation createUser($user:UserInput){
        createUser(input: $user) {
         username
         firstName
         lastName
         enabled
         roles
         password
        }
      }
    `;

export const updateUser = gql`
      mutation updateUser($user:UserInput){
        updateUser(input: $user) {
         username
         firstName
         lastName
         enabled
         roles
         password
        }
      }
    `;
