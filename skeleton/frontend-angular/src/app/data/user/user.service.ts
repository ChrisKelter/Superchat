import { Injectable } from '@angular/core';
import {Apollo} from 'apollo-angular';
import {Observable, pipe} from 'rxjs';
import {User} from './user';
import gql from 'graphql-tag';
import {map} from 'rxjs/operators';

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
}
