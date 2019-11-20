import {async, ComponentFixture, TestBed} from '@angular/core/testing';

import {SuperChannelComponent} from './super-channel.component';

describe('SuperChannelComponent', () => {
  let component: SuperChannelComponent;
  let fixture: ComponentFixture<SuperChannelComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ SuperChannelComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SuperChannelComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
