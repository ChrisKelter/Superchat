import {TestBed} from '@angular/core/testing';

import {MessageService} from './message.service';
import {TEST_IMPORTS} from "../../../../test-imports";

describe('ChannelService', () => {
  beforeEach(() => TestBed.configureTestingModule({
    imports: TEST_IMPORTS}));

  it('should be created', () => {
    const service: MessageService = TestBed.get(MessageService);
    expect(service).toBeTruthy();
  });
});
