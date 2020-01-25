import {async, ComponentFixture, TestBed} from '@angular/core/testing';

import {SuperChannelComponent} from './super-channel.component';
import {TEST_IMPORTS} from "../../../../test-imports";
import {NO_ERRORS_SCHEMA} from "@angular/core";

describe('SuperChannelComponent', () => {
  let component: SuperChannelComponent;
  let fixture: ComponentFixture<SuperChannelComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ SuperChannelComponent ],
      imports: TEST_IMPORTS,

      schemas: [ NO_ERRORS_SCHEMA ]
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
