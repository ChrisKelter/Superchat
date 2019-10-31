import {Injectable} from '@angular/core';
import {Apollo} from 'apollo-angular';
import {Observable} from 'rxjs';
import {User} from './user';
import {map} from 'rxjs/operators';
import {
  allUsers,
  AllUsers,
  AuthUser,
  authUser,
  createUSer,
  CreateUser,
  deleteUser,
  DeleteUser,
  updateUser,
  UpdateUser,
  userByName,
  UserByUsername
} from './user.queries';

@Injectable({
  providedIn: 'root'
})
export class UserService {

  constructor(private apollo: Apollo) {
  }

  public getUserByUsername(username: string): Observable<User> {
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
        mutation: createUSer,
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
