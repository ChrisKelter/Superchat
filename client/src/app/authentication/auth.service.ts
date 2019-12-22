import {Injectable} from '@angular/core';
import {JwtHelperService} from '@auth0/angular-jwt';
import {Apollo} from 'apollo-angular';
import {AuthData} from './AuthData';
import {map} from 'rxjs/operators';
import {Observable} from 'rxjs';
import {
  initPasswordReset,
  InitPasswordReset,
  Login,
  login, resetPasswordTokenExists,
  ResetPasswordTokenExists,
  RefreshAccessToken,
  refreshAccessToken, ResetPassword, resetPassword
} from './auth.queries';
import {UserRole} from '../data/user/user';
import {ACCESS_TOKEN, REFRESH_TOKEN} from '../app.config';
import {AuthStorageService} from './auth-storage.service';

/**
 * Service for Authentication
 * @author Christopher Kelter
 * @version 1.0
 */
@Injectable({
  providedIn: 'root'
})
export class AuthService {
  constructor(private apollo: Apollo) {
  }

  /**
   * Checks if stores access token is expired. Returns true if expired.
   * @return boolean
   */
  public isAccessTokenExpired(): boolean {
    const jwtHelper = new JwtHelperService();
    return jwtHelper.isTokenExpired(AuthStorageService.getAccessToken());
  }

  public getUsername(): string {
    if (this.isAuthenticated()) {
      const jwtHelper = new JwtHelperService();
      return jwtHelper.decodeToken(AuthStorageService.getAccessToken()).sub;
    }
  }

  /**
   * Retrieve roles if JWT access token exists
   */
  public getRoles(): string[] {
    if (AuthStorageService.getAccessToken()) {
      const jwtHelper = new JwtHelperService();
      const decodedToken = jwtHelper.decodeToken(AuthStorageService.getAccessToken());
      return decodedToken.roles;
    }
    return [];
  }

  /**
   * Checks if current user has specific authority / role. Return if user has role
   * @param roles to check
   * @return boolean
   */
  public hasAuthority(roles: UserRole[]): boolean {
    for (const role of roles) {
      if (!this.getRoles().includes(role)) {
        return false;
      }
    }
    return true;
  }

  /**
   * Checks if current user is authenticated. Returns true if access token exists
   * @return boolean
   */
  public isAuthenticated(): boolean {
    return AuthStorageService.isAuthenticated();
  }

  /**
   * Removes JWT access token from sessionStorage
   */
  public deleteAccessToken() {
    sessionStorage.removeItem(ACCESS_TOKEN);
  }

  /**
   * Removes refresh token from sessionStorage
   */
  public deleteRefreshToken() {
    sessionStorage.removeItem(REFRESH_TOKEN);
  }

  /**
   * Clears the store of the ApolloClient, sends a login request to the GraphQL server,
   * returns the result as an Observable and saves JWT access token and refresh token if login was successful
   * @param username of user to login
   * @param password of user to login
   * @return Observable<AuthData>
   */
  public login(username: string, password: string): Observable<AuthData> {
    return this.apollo.mutate<Login>({
      mutation: login,
      variables: {username, password}
    }).pipe(map(res => {
      const authData = Object.assign(new AuthData(), res.data.login);
      // save tokens
      if (authData.success) {
        AuthStorageService.setRefreshToken(authData.refreshToken);
        AuthStorageService.setAccessToken(authData.accessToken);
      }

      return authData;
    }));
  }

  /**
   * Deletes all stored tokens and clears Apollo Client store
   */
  public logout(): Promise<any> {
    // delete jwt token
    this.deleteAccessToken();
    this.deleteRefreshToken();

    // delete apollo client cache
    return this.apollo.getClient().clearStore();
  }

  /**
   * Sends an to retrieve an new JWT access token, if request was successful
   * saves access token and clears apollo client store
   */
  public refreshAccessToken(): Observable<AuthData> {

    return this.apollo.mutate<RefreshAccessToken>({
      mutation: refreshAccessToken,
      variables: {refreshToken: AuthStorageService.getRefreshToken()}
    }).pipe(map(res => {
      const authData = Object.assign(new AuthData(), res.data.refreshAccessToken);
      if (authData.success) {
        AuthStorageService.setAccessToken(authData.accessToken);  // save new JWT access token
      }
      return authData;
    }));
  }

  public initResetPassword(username: string, captchaToken: string): Observable<boolean> {
    return this.apollo.mutate<InitPasswordReset>({
      mutation: initPasswordReset,
      variables: {username, captchaToken}
    }).pipe(map(res => {
      return res.data.initResetPassword;
    }));
  }

  public passwordRestTokenExists(token: string): Observable<boolean> {
    return this.apollo.mutate<ResetPasswordTokenExists>({
      mutation: resetPasswordTokenExists,
      variables: {token}
    }).pipe(map(res => {
      return res.data.resetPasswordTokenExists;
    }));
  }

  public resetPassword(password: string, token: string): Observable<boolean> {
    return this.apollo.mutate<ResetPassword>({
      mutation: resetPassword,
      variables: {password, token}
    }).pipe(map(res => {
      return res.data.resetPassword;
    }));
  }

  isChannelEditor() {
    return this.hasAuthority([UserRole.CHANNEL_EDITOR]);
  }

  isAdmin() {
    return this.hasAuthority([UserRole.ADMIN]);
  }
}
