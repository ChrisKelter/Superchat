import {ACCESS_TOKEN, REFRESH_TOKEN} from '../app.config';

export class AuthStorageService {
  /**
   * Retrieve JWT access token from sessionStorage
   * @return string
   */
  public static getAccessToken(): string {
    return sessionStorage.getItem(ACCESS_TOKEN);
  }

  /**
   * Stores JWT access token in sessionStorage
   * @param token to store
   */
  public static setAccessToken(token: string) {
    sessionStorage.setItem(ACCESS_TOKEN, token);
  }

  /**
   * Retrieve refresh token from sessionStorage
   * @return string
   */
  public static getRefreshToken(): string {
    return sessionStorage.getItem(REFRESH_TOKEN);
  }

  /**
   * Stores refresh token to sessionStorage
   * @param token to store
   */
  public static setRefreshToken(token: string) {
    sessionStorage.setItem(REFRESH_TOKEN, token);
  }

  public static isAuthenticated(): boolean {
    return !!this.getAccessToken();
  }
}
