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

/**
 * Services for sending requests to retrieve and manipulate user data
 * @author Christopher Kelter, Oskar Neuhuber
 * @version 1.1
 */
@Injectable({
  providedIn: 'root'
})
export class UserService {

  constructor(private apollo: Apollo) {
  }

  /**
   * Sends request to retrieve user with specific username
   * @param username of user
   * @return Observable<User>
   */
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

  /**
   * Sends request to retrieve currently logged in user
   * @return Observable<User>
   */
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

  /**
   * Retrieve all users
   * @return Observable<User[]>
   */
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

  /**
   * Sends request to add specific user and returns new user object if saving was successful
   * @param user to add
   * @return Observable<User>
   */
  public addUser(user: User) {
    return this.apollo
      .mutate<CreateUser>({
        mutation: createUSer,
        variables: {user}
      }).pipe(map(res => {
        return res.data.createUser;
      }));
  }

  /**
   * Sends request to update specific user and returns updated user if saving was successful
   * @param user to update
   * @return Observable<User>
   */
  public editUser(user: User) {
    return this.apollo
      .mutate<UpdateUser>({
        mutation: updateUser,
        variables: {user}
      }).pipe(map(res => {
        return res.data.updateUser;
      }));
  }

  /**
   * Sends request to delete a specific user and returns true if deleting was successful
   * @param user to delete
   * @return Observable<boolean>
   */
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
