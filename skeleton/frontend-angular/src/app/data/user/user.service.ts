import { Injectable } from '@angular/core';
import {Apollo} from 'apollo-angular';
import {Observable, pipe} from 'rxjs';
import {User} from './user';
import gql from 'graphql-tag';
import {map} from 'rxjs/operators';
import {ApolloQueryResult} from 'apollo-client';

@Injectable({
  providedIn: 'root'
})
export class UserService {

  constructor(private apollo: Apollo) { }

  public getUserByUsername(username: string): Observable<User> {
    return this.apollo
      .query({
        query: gql`
          {
            userByUsername(username: "${username}") {
              username
              firstName
              lastName
              roles
              enabled
            }
          }
        `,
      })
      .pipe(
        map(result => {
          // @ts-ignore
          return Object.assign(new User(), result.data.userByUsername);
        })
    );
  }

  public getCurrentUser(): Observable<User> {
    return this.apollo
      .query({
        query: gql`
          {
            authUser {
              username
              firstName
              lastName
              roles
              enabled
            }
          }
        `,
      })
      .pipe(
        map(result => {
          // @ts-ignore
          return Object.assign(new User(), result.data.authUser);
        })
      );
  }

  public getAllUsers(): Observable<User[]> {
    return this.apollo
      .query({
        query: gql`
          {
            allUsers {
              username
              firstName
              lastName
              roles
              enabled
            }
          }
        `,
      })
      .pipe(
        map(result => {
          // @ts-ignore
          return Object.assign([new User()], result.data.allUsers);
        })
      );
  }

  public addUser(user: User) {
    return this.apollo
      .mutate({
        mutation: gql`
          mutation {
            createUser(input: {
              username: "${user.username}",
              firstName: "${user.firstName}",
              lastName: "${user.lastName}",
              enabled: ${user.enabled},
              roles: ${JSON.stringify(user.roles)},
              password: "${user.password}"
            }) {
             username
             firstName
             lastName
             enabled
             roles
             password
            }
          }
        `,
      }).pipe(map(res => {
        // @ts-ignore
        return res.data.createUser;
      }));
  }

  public editUser(user: User) {
    return this.apollo
      .mutate({
        mutation: gql`
          mutation {
            updateUser(input: {
              username: "${user.username}",
              firstName: "${user.firstName}",
              lastName: "${user.lastName}",
              enabled: ${user.enabled},
              roles: ${JSON.stringify(user.roles)},
              password: "${user.password}"
            }) {
             username
             firstName
             lastName
             enabled
             roles
             password
            }
          }
        `,
      }).pipe(map(res => {
        // @ts-ignore
        return res.data.updateUser;
      }));
  }

  public deleteUser(user: User): Observable<boolean> {
    return this.apollo
      .mutate({
        mutation: gql`
          mutation {
            deleteUser(username: "${user.username}")
          }
        `,
      }).pipe(map(res => {
        // @ts-ignore
        return res.data.deleteUser;
      }));
  }
}
