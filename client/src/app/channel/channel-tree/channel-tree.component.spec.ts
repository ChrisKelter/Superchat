import {async, ComponentFixture, TestBed} from '@angular/core/testing';

import {ChannelTreeComponent} from './channel-tree.component';

describe('ChannelTreeComponent', () => {
  let component: ChannelTreeComponent;
  let fixture: ComponentFixture<ChannelTreeComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ ChannelTreeComponent ]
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
