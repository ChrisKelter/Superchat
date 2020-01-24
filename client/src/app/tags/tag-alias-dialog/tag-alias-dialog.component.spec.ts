import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { TagAliasDialogComponent } from './tag-alias-dialog.component';

describe('TagAliasDialogComponent', () => {
  let component: TagAliasDialogComponent;
  let fixture: ComponentFixture<TagAliasDialogComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ TagAliasDialogComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(TagAliasDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
