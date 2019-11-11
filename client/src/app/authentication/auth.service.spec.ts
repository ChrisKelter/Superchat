import {TestBed} from '@angular/core/testing';

import {AuthService} from './auth.service';
import {ApolloTestingModule} from 'apollo-angular/testing';
import {UserRole} from '../data/user/user';

const ACCESS_TOKEN = 'eyJhbGciOiJIUzUxMiJ9' +
  '.eyJzdWIiOiJhZG1pbiIsInJvbGVzIjpbIkNIQU5ORUxfRURJVE9SIiwiVVNFUiIsIkFETUlOIl0sImV4cCI6MTU3MzQ4NTExNiwiaWF0IjoxNTczNDg1MDU2fQ' +
  '.cEdFe3o-SfioSfpyRhgShSP-c6blhqV1GYnynpX6IOWoG51j5iZmlC8MMZ9bpSvDci_hMFTlnHIG89qlaocFmg';

const REFRESH_TOKEN = 'YWRtaW7vv73vv73vv73vv73vv73vv71/Ue+/vTE1NzYwNzY3OTU4MTU=';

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
    expect(service.hasAuthority([
      UserRole[UserRole.ADMIN],
      UserRole[UserRole.CHANNEL_EDITOR],
      UserRole[UserRole.USER]])).toBeTruthy();
  });

  it('should retrieve roles', () => {
    const service: AuthService = TestBed.get(AuthService);
    service.setAccessToken(ACCESS_TOKEN);
    const roles: string[] = service.getRoles();
    expect(roles.length).toBe(3);
    expect(roles).toContain(UserRole[UserRole.ADMIN]);
    expect(roles).toContain(UserRole[UserRole.CHANNEL_EDITOR]);
    expect(roles).toContain(UserRole[UserRole.USER]);
  });

  it('should be expired', () => {
    const service: AuthService = TestBed.get(AuthService);
    service.setAccessToken(ACCESS_TOKEN);
    expect(service.isAccessTokenExpired()).toBeTruthy();
  });
});
