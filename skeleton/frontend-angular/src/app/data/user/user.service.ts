import {Injectable} from '@angular/core';
import {Apollo} from 'apollo-angular';
import {Observable} from 'rxjs';
import {User} from './user';
import gql from 'graphql-tag';
import {map} from 'rxjs/operators';
import {allUsers, authUser, deleteUser, addUser, updateUser} from './user.queries';

@Injectable({
  providedIn: 'root'
})
export class UserService {

  constructor(private apollo: Apollo) {
  }

  public getUserByUsername(username: string): Observable<User> {
    // outsourcing this gql breaks everything???
    const userByName = gql`
      query userByUsername($username:String!){
        userByUsername(username: "username) {
          username
          firstName
          lastName
          roles
          enabled
        }
      }
    `;
    return this.apollo
      .query({
        query: userByName,
        variables: {username}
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
        query: authUser,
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
        query: allUsers,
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
        mutation: addUser,
        variables: {user}
      }).pipe(map(res => {
        // @ts-ignore
        return res.data.createUser;
      }));
  }

  public editUser(user: User) {
    return this.apollo
      .mutate({
        mutation: updateUser,
        variables: {user}
      }).pipe(map(res => {
        // @ts-ignore
        return res.data.updateUser;
      }));
  }

  public deleteUser(user: User): Observable<boolean> {
    return this.apollo
      .mutate({
        mutation: deleteUser,
        variables: {username: user.username}
      }).pipe(map(res => {
        // @ts-ignore
        return res.data.deleteUser;
      }));
  }
}
