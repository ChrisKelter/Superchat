import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { SubChannelDialogComponent } from './sub-channel-dialog.component';

describe('SubChannelDialogComponent', () => {
  let component: SubChannelDialogComponent;
  let fixture: ComponentFixture<SubChannelDialogComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ SubChannelDialogComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SubChannelDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
