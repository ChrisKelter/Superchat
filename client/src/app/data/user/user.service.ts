import {Injectable} from '@angular/core';
import {Apollo} from 'apollo-angular';
import {Observable, Subject} from 'rxjs';
import {User} from './user';
import {map} from 'rxjs/operators';
import {
  allDepartments,
  AllDepartments,
  allUsers,
  AllUsers,
  AuthUser,
  authUser,
  createUser,
  CreateUser,
  deleteUser,
  DeleteUser, updatePassword, UpdatePassword,
  updateUser,
  UpdateUser,
  userByName,
  UserByUsername
} from './user.queries';
import {Department} from './department';

/**
 * Services for sending requests to retrieve and manipulate user data
 * @author Christopher Kelter, Oskar Neuhuber
 * @version 1.1
 */
@Injectable({
  providedIn: 'root'
})
export class UserService {
  private updatedUser = new Subject<string>();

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
   * @param avatar to upload
   * @return Observable<User>
   */
  public addUser(user: User, avatar: File) {
    return this.apollo
      .mutate<CreateUser>({
        mutation: createUser,
        variables: {user, avatar},
        context: {useMultipart: true}
      }).pipe(map(res => {
        return res.data.createUser;
      }));
  }

  /**
   * Sends request to update specific user and returns updated user if saving was successful
   * @param user to update
   * @param avatar to upload
   * @return Observable<User>
   */
  public editUser(user: User, avatar: File) {
    return this.apollo
      .mutate<UpdateUser>({
        mutation: updateUser,
        variables: {user, avatar}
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

  /**
   * Retrieve all departments
   * @return Observable<Department[]>
   */
  public getAllDepartments(): Observable<Department[]> {
    return this.apollo
      .query<AllDepartments>({
        query: allDepartments,
      })
      .pipe(
        map(result => {
          return Object.assign([new Department()], result.data.allDepartments);
        })
      );
  }

  updatePassword(oldPassword: string, newPassword: string): Observable<boolean> {
    return this.apollo.mutate<UpdatePassword>({
      mutation: updatePassword,
      variables: {oldPassword, newPassword}
    }).pipe(map(res => {
      return res.data.updatePassword;
    }));
  }

  getUpdatedUser(): Observable<string> {
    return this.updatedUser.asObservable();
  }

  setUpdatedUser(message: string) {
    this.updatedUser.next(message);
  }
}
