import {async, ComponentFixture, TestBed} from '@angular/core/testing';

import {ManageChannelDialogComponent} from './manage-channel-dialog.component';

describe('ManageChannelDialogComponent', () => {
  let component: ManageChannelDialogComponent;
  let fixture: ComponentFixture<ManageChannelDialogComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ManageChannelDialogComponent]
    })
      .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ManageChannelDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
