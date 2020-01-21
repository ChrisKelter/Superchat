import gql from 'graphql-tag';
import {User} from './user';
import {Department} from './department';


export interface AuthUser {
  authUser: User;
}
export const authUser = gql`
      query authUser{
        authUser {
          username
          firstName
          lastName
          roles
          enabled
          avatar
          phone
          office
          email
          emailProperty
          department {
            id
            name
          }
        }
      }
    `;

export interface AllUsers {
  allUsers: User[];
}

export const allUsers = gql`
      query allUsers{
        allUsers {
          username
          firstName
          lastName
          roles
          enabled
          phone
          office
          email
          emailProperty
          department {
            id
            name
          }
        }
      }
    `;

export interface DeleteUser {
  deleteUser: boolean;
}

export const deleteUser = gql`
      mutation deleteUser($username:String!){
        deleteUser(username: $username)
      }
    `;

export interface CreateUser {
  createUser: User;
}

export const createUser = gql`
      mutation createUser($user:UserInput, $avatar: Upload){
        createUser(input: $user, avatar: $avatar) {
         username
         firstName
         lastName
         enabled
         roles
         password
         phone
         office
         email
         emailProperty
         department {
            id
            name
          }
        }
      }
    `;

export interface UpdateUser {
  updateUser: User;
}

export const updateUser = gql`
      mutation updateUser($user:UserInput, $avatar: Upload){
        updateUser(input: $user, avatar: $avatar) {
         username
         firstName
         lastName
         enabled
         roles
         password
         phone
         office
         email
         emailProperty
         department {
            id
            name
          }
        }
      }
    `;

export interface UserByUsername {
  userByUsername: User;
}

export const userByName = gql`
      query userByUsername($username:String!){
        userByUsername(username: $username) {
          username
          firstName
          lastName
          roles
          enabled
          avatar
          phone
          office
          email
          emailProperty
          department {
            id
            name
          }
        }
      }
    `;

export interface AllDepartments {
  allDepartments: Department[];
}

export const allDepartments = gql`
      query allDepartments {
        allDepartments {
          id
          name
        }
      }
    `;

export const updatePassword = gql`
      mutation updatePassword($oldPassword:String!, $newPassword:String!){
        updatePassword(oldPassword: $oldPassword, newPassword:$newPassword)
      }
    `;

export interface UpdatePassword {
  updatePassword: boolean;
}
