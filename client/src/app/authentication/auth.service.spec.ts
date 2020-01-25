import {TestBed} from '@angular/core/testing';

import {AuthService} from './auth.service';
import {TEST_IMPORTS} from "../../../test-imports";
import {AuthStorageService} from "./auth-storage.service";
import {UserRole} from "../data/user/user";

const ACCESS_TOKEN = 'eyJhbGciOiJIUzUxMiJ9' +
  '.eyJzdWIiOiJhZG1pbiIsInJvbGVzIjpbIkNIQU5ORUxfRURJVE9SIiwiVVNFUiIsIkFETUlOIl0sImV4cCI6MTU3MzQ4NTExNiwiaWF0IjoxNTczNDg1MDU2fQ' +
  '.cEdFe3o-SfioSfpyRhgShSP-c6blhqV1GYnynpX6IOWoG51j5iZmlC8MMZ9bpSvDci_hMFTlnHIG89qlaocFmg';

const REFRESH_TOKEN = 'YWRtaW7vv73vv73vv73vv73vv73vv71/Ue+/vTE1NzYwNzY3OTU4MTU=';

function setMockTokens() {
  AuthStorageService.setAccessToken(ACCESS_TOKEN);
  AuthStorageService.setRefreshToken(REFRESH_TOKEN);
}

describe('AuthService', () => {
  beforeEach(() =>
    TestBed.configureTestingModule({
      imports: TEST_IMPORTS

    }));

  it('should be created', () => {
    const service: AuthService = TestBed.get(AuthService);
    expect(service).toBeTruthy();
  });

  it('should not be authenticated without token', () => {
    const service: AuthService = TestBed.get(AuthService);
    AuthStorageService.setAccessToken("");

    expect(service.isAuthenticated()).toBeFalsy();
  });

  it('should be authenticated with token', () => {
    const service: AuthService = TestBed.get(AuthService);
    setMockTokens();

    expect(service.isAuthenticated()).toBeTruthy();
  });

  it('should be editor with token', () => {
    const service: AuthService = TestBed.get(AuthService);
    setMockTokens();

    expect(service.isChannelEditor()).toBeTruthy();
  });

  it('should not be authenticated after deletion of token', () => {
    const service: AuthService = TestBed.get(AuthService);
    setMockTokens();

    service.deleteAccessToken();
    expect(service.isAuthenticated()).toBeFalsy();
  });

  it('should not be authenticated after logout', async () => {
    const service: AuthService = TestBed.get(AuthService);
    setMockTokens();

    await service.logout().finally(() => {
        let authenticated = service.isAuthenticated();
        expect(authenticated).toBeFalsy();
      });
  });


  it('should have roles', () => {
    const service: AuthService = TestBed.get(AuthService);
    setMockTokens();
    expect(service.hasAuthority([
      UserRole.ADMIN,
      UserRole.CHANNEL_EDITOR,
      UserRole.USER])).toBeTruthy();
  });


  it('should retrieve roles', () => {
    const service: AuthService = TestBed.get(AuthService);
    setMockTokens();
    const roles: string[] = service.getRoles();
    expect(roles.length).toBe(3);
    expect(roles).toContain(UserRole.ADMIN);
    expect(roles).toContain(UserRole.CHANNEL_EDITOR);
    expect(roles).toContain(UserRole.USER);
  });

  it('should be expired', () => {
    const service: AuthService = TestBed.get(AuthService);
    setMockTokens();
    expect(service.isAccessTokenExpired()).toBeTruthy();
  });
});
