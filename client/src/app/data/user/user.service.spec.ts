import {TestBed} from '@angular/core/testing';

import {UserService} from './user.service';
import {TEST_IMPORTS} from "../../../../test-imports";

describe('UserService', () => {
  beforeEach(() => TestBed.configureTestingModule({
    imports: TEST_IMPORTS}));

  it('should be created', () => {
    const service: UserService = TestBed.get(UserService);
    expect(service).toBeTruthy();
  });
});
