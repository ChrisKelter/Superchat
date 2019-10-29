import {Injectable} from '@angular/core';
import {
  HttpRequest,
  HttpHandler,
  HttpEvent,
  HttpInterceptor, HttpErrorResponse
} from '@angular/common/http';
import {BehaviorSubject, Observable} from 'rxjs';
import {AuthService} from './auth.service';
import { filter, switchMap, take} from 'rxjs/operators';
import {AuthData} from './AuthData';
import {Router} from '@angular/router';

/**
 * TokenInterceptor adds the JWT to the HTTP header if user is logged in.
 * If the JWT is expired it requests a new JWT with a refresh token
 * Source: https://angular-academy.com/angular-jwt/#json-web-token
 * @author Christopher Kelter
 * @version 1.0
 */
@Injectable()
export class TokenInterceptor implements HttpInterceptor {
  private isRefreshing = false;
  private refreshTokenSubject: BehaviorSubject<any> = new BehaviorSubject<any>(null);

  constructor(private authService: AuthService, private router: Router) {}

    intercept(req: HttpRequest<any>,
              next: HttpHandler): Observable<HttpEvent<any>> {

      if (this.authService.getAccessToken()) {
        if (this.authService.isAccessTokenExpired()) {
          // if query contains refreshAccessToken mutation send request without Auth header
          if (String(req.body.query).includes('refreshAccessToken')) {
            return next.handle(req);
          }

          // fetch new access token via refresh token
          return this.handleUnauthorizedError(req, next);
        } else {
          // JWT is valid: add token to header
          return next.handle(this.addToken(req, this.authService.getAccessToken()));
        }
      } else {
        // no JWT saved: send request without JWT in header
        return next.handle(req);
      }
    }

  /**
   * Clones the request and adds to the cloned request the Authorization tag to the header with JWT access token
   * @param request httpRequest
   * @param token to add to request
   * @return HttpRequest<any>
   */
    private addToken(request: HttpRequest<any>, token: string) {
        return request.clone({
          headers: request.headers.set(
            'Authorization', 'Bearer ' + token
          )
        });
    }

  /**
   * Sends request to retrieve new JWT access token and queue all HTTP requests -block all other http requests.
   * If request was successful and a new JWT access token has been retrieved the blocked HTTP requests will be released.
   * If request failed the current user will be redirected to the login page
   * @param request HttpRequest
   * @param next HttpHandler
   * @return HttpRequest<any>
   */
  private handleUnauthorizedError(request: HttpRequest<any>, next: HttpHandler) {
        if (!this.isRefreshing) {
          this.isRefreshing = true;
          this.refreshTokenSubject.next(null);

          return this.authService.refreshAccessToken().pipe(switchMap((data: AuthData) => {
            this.isRefreshing = false;

            if (data.success) {
              this.refreshTokenSubject.next(this.authService.getAccessToken());
              return next.handle(this.addToken(request, this.authService.getAccessToken()));
            } else {
              this.authService.logout();
              this.router.navigateByUrl('/login');
            }
          }));
        } else {
          return this.refreshTokenSubject.pipe(
            filter(data => data != null),
            take(1),
            switchMap(token => next.handle(this.addToken(request, token)) )
            );
        }
    }
}
