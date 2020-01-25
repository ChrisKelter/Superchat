import {async, ComponentFixture, TestBed} from '@angular/core/testing';

import {ChannelTreeComponent} from './channel-tree.component';
import {TEST_IMPORTS} from "../../../../test-imports";

describe('ChannelTreeComponent', () => {
  let component: ChannelTreeComponent;
  let fixture: ComponentFixture<ChannelTreeComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ ChannelTreeComponent ],
      imports: TEST_IMPORTS
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ChannelTreeComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
