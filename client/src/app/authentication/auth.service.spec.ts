import {TestBed} from '@angular/core/testing';

import {AuthService} from './auth.service';
import {ApolloTestingModule} from 'apollo-angular/testing';
import {UserRole} from '../data/user/user';

const ACCESS_TOKEN = 'eyJhbGciOiJIUzUxMiJ9.' +
  'eyJzdWIiOiJhZG1pbiIsInJvbGVzIjpbIkFETUlOIiwiU1RVREVOVCIsIlRFQUNIRVIiXSwiZXhwIjoxNTcyODAyMDgxLCJpYXQiOjE1NzI4MDIwMjF9.' +
  'kTrG5YpA1T3dWtUblq6AGIh6gpU8KC2VzlpFXGPE-ByqgSUIx1t0uVIVlbHVspvcy0frkWY0Ya2LJTCBE3ClYg';

const REFRESH_TOKEN = 'YWRtaW7vv70k77+977+977+977+977+977+977+977+9MTU3NTM5NDAyMzExNA==';

describe('AuthService', () => {
  beforeEach(() =>
    TestBed.configureTestingModule({
      imports: [ApolloTestingModule]
    }));

  it('should be created', () => {
    const service: AuthService = TestBed.get(AuthService);
    expect(service).toBeTruthy();
  });

  it('should save and retrieve token', () => {
    const service: AuthService = TestBed.get(AuthService);
    service.setAccessToken(ACCESS_TOKEN);
    const retrievedToken = service.getAccessToken();
    expect(retrievedToken).toBe(ACCESS_TOKEN);
  });

  it('should save and retrieve refresh token', () => {
    const service: AuthService = TestBed.get(AuthService);
    service.setRefreshToken(REFRESH_TOKEN);
    const retrievedToken = service.getRefreshToken();
    expect(retrievedToken).toBe(REFRESH_TOKEN);
  });

  it('should delete tokens after logout', () => {
    const service: AuthService = TestBed.get(AuthService);
    service.setAccessToken(ACCESS_TOKEN);
    service.setRefreshToken(REFRESH_TOKEN);
    service.logout();
    const accessToken = service.getAccessToken();
    const refreshToken = service.getRefreshToken();
    expect(accessToken).toBeFalsy();
    expect(refreshToken).toBeFalsy();
  });

  it('should have roles', () => {
    const service: AuthService = TestBed.get(AuthService);
    service.setAccessToken(ACCESS_TOKEN);
    expect(service.hasAuthority(['ADMIN', 'TEACHER', 'STUDENT'])).toBeTruthy();
  });

  it('should retrieve roles', () => {
    const service: AuthService = TestBed.get(AuthService);
    service.setAccessToken(ACCESS_TOKEN);
    const roles: string[] = service.getRoles();
    expect(roles.length).toBe(3);
    expect(roles).toContain(UserRole[UserRole.ADMIN]);
    expect(roles).toContain(UserRole[UserRole.TEACHER]);
    expect(roles).toContain(UserRole[UserRole.STUDENT]);
  });

  it('should be expired', () => {
    const service: AuthService = TestBed.get(AuthService);
    service.setAccessToken(ACCESS_TOKEN);
    expect(service.isAccessTokenExpired()).toBeTruthy();
  });
});
