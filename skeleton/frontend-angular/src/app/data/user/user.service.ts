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
      .query<UserByUsername>({
        query: userByName,
        variables: {username}
      })
      .pipe(
        map(result => {
          return Object.assign(new User(), result.data.userByUsername);
        })
      );
  }

  public getCurrentUser(): Observable<User> {
    return this.apollo
      .query<AuthUser>({
        query: authUser,
      })
      .pipe(
        map(result => {
          return Object.assign(new User(), result.data.authUser);
        })
      );
  }

  public getAllUsers(): Observable<User[]> {
    return this.apollo
      .query<AllUsers>({
        query: allUsers,
      })
      .pipe(
        map(result => {
          return Object.assign([new User()], result.data.allUsers);
        })
      );
  }

  public addUser(user: User) {
    return this.apollo
      .mutate<CreateUser>({
        mutation: addUser,
        variables: {user}
      }).pipe(map(res => {
        return res.data.createUser;
      }));
  }

  public editUser(user: User) {
    return this.apollo
      .mutate<UpdateUser>({
        mutation: updateUser,
        variables: {user}
      }).pipe(map(res => {
        return res.data.updateUser;
      }));
  }

  public deleteUser(user: User): Observable<boolean> {
    return this.apollo
      .mutate<DeleteUser>({
        mutation: deleteUser,
        variables: {username: user.username}
      }).pipe(map(res => {
        return res.data.deleteUser;
      }));
  }
}

interface CreateUser {
    createUser: User;
}

interface UpdateUser {
    updateUser: User;
}

interface DeleteUser {
    deleteUser: boolean;
}

interface AllUsers {
    allUsers: User[];
}

interface AuthUser {
  authUser: User;
}

interface UserByUsername {
  userByUsername: User;
}
