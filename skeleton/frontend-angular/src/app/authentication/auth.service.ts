import { Injectable } from '@angular/core';
import { JwtHelperService } from '@auth0/angular-jwt';
import {Apollo} from 'apollo-angular';
import gql from 'graphql-tag';
import {AuthData} from './AuthData';
import {map} from 'rxjs/operators';
import {Observable} from 'rxjs';

const ACCESS_TOKEN = 'access_token';
const REFRESH_TOKEN = 'refresh_token';

/**
 * Service for Authentication
 * @author Christopher Kelter
 * @version 1.0
 */
@Injectable({
  providedIn: 'root'
})
export class AuthService {

  constructor(private apollo: Apollo) { }

  /**
   * Retrieve JWT access token from sessionStorage
   * @return string
   */
  public getAccessToken(): string {
    return sessionStorage.getItem(ACCESS_TOKEN);
  }

  /**
   * Stores JWT access token in sessionStorage
   * @param token to store
   */
  public setAccessToken(token: string) {
    sessionStorage.setItem(ACCESS_TOKEN, token);
  }

  /**
   * Retrieve refresh token from sessionStorage
   * @return string
   */
  public getRefreshToken(): string {
    return sessionStorage.getItem(REFRESH_TOKEN);
  }

  /**
   * Stores refresh token to sessionStorage
   * @param token to store
   */
  public setRefreshToken(token: string) {
    sessionStorage.setItem(REFRESH_TOKEN, token);
  }

  /**
   * Checks if stores access token is expired. Returns true if expired.
   * @return boolean
   */
  public isAccessTokenExpired(): boolean {
    const jwtHelper = new JwtHelperService();
    return jwtHelper.isTokenExpired(this.getAccessToken());
  }

  public getRoles(): string[] {
    if (this.getAccessToken()) {
      const jwtHelper = new JwtHelperService();
      const decodedToken = jwtHelper.decodeToken(this.getAccessToken());
      return decodedToken.roles;
    }
    return [];
  }

  public hasAuthority(roles: string[]): boolean {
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
    return this.getAccessToken() != null;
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
  public login(username: string, password: string): Observable<AuthData>  {
    return this.apollo.mutate({
      mutation: gql`
             mutation {
                login(username: "${username}", password: "${password}") {
                  success
                  accessToken
                  refreshToken
                }
              }
        `,
    }).pipe(map(res => {
      // @ts-ignore
      const authData =  Object.assign(new AuthData(), res.data.login);
      // save tokens
      if (authData.success) {
        this.setRefreshToken(authData.refreshToken);
        this.setAccessToken(authData.accessToken);
      }

      return authData;
    }));
  }

  /**
   * Deletes all stored tokens and clears Apollo Client store
   */
  public logout() {
    // delete jwt token
    this.deleteAccessToken();
    this.deleteRefreshToken();

    // delete appolo client cache
    this.apollo.getClient().clearStore();
  }

  /**
   * Sends an to retrieve an new JWT access token, if request was successful
   * saves access token and clears apollo client store
   */
  public refreshAccessToken(): Observable<AuthData> {
    return this.apollo.mutate({
      mutation: gql `
        mutation {
          refreshAccessToken(refreshToken: "${this.getRefreshToken()}") {
            success
            accessToken
            refreshToken
          }
        }
      `,
    }).pipe(map(res => {
      // @ts-ignore
      const authData = Object.assign(new AuthData(), res.data.refreshAccessToken);
      if (authData.success) {
        this.setAccessToken(authData.accessToken);  // save new JWT access token
      }
      return authData;
    }));
  }
}
