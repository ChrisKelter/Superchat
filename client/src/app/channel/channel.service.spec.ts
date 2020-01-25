import {TestBed} from '@angular/core/testing';

import {ChannelService} from './channel.service';
import {TEST_IMPORTS} from "../../../test-imports";

describe('ChannelService', () => {
  beforeEach(() => TestBed.configureTestingModule({
    imports: TEST_IMPORTS}));

  it('should be created', () => {
    const service: ChannelService = TestBed.get(ChannelService);
    expect(service).toBeTruthy();
  });
});
