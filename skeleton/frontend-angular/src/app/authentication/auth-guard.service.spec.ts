import {TestBed} from '@angular/core/testing';

import {AuthGuardService} from './auth-guard.service';
import {AuthService} from './auth.service';
import {Router} from '@angular/router';
import {Apollo} from 'apollo-angular';

describe('AuthGuardService', () => {
  beforeEach(() =>
    TestBed.configureTestingModule({
      providers: [AuthService, {provide: Router}, Apollo]
    }));

  it('should be created', () => {
    const service: AuthGuardService = TestBed.get(AuthGuardService);
    expect(service).toBeTruthy();
  });
});
