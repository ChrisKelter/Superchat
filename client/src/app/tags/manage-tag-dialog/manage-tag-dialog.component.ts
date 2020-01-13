import {Component, Inject, OnInit} from '@angular/core';
import {CrossFieldErrorMatcher} from '../../error/CrossFieldErrorMatcher';
import {MAT_DIALOG_DATA, MatDialogRef} from '@angular/material';
import {AbstractControl, FormBuilder, FormGroup, ValidatorFn, Validators} from '@angular/forms';
import {UserService} from '../../data/user/user.service';
import {AuthService} from '../../authentication/auth.service';
import {User, UserRole} from '../../data/user/user';
import {Department} from '../../data/user/department';
import {Observable} from 'rxjs';
import {map, startWith} from 'rxjs/operators';
import {Tag} from '../Tag';
import {TagService} from '../tag.service';

@Component({
  selector: 'app-manage-tag-dialog',
  templateUrl: './manage-tag-dialog.component.html',
  styleUrls: ['./manage-tag-dialog.component.css']
})
export class ManageTagDialogComponent implements OnInit {
  errorMatcher = new CrossFieldErrorMatcher();

  constructor(
    private dialogRef: MatDialogRef<ManageTagDialogComponent>,
    private formBuilder: FormBuilder,
    private tagService: TagService,
    @Inject(MAT_DIALOG_DATA) public data
  ) {
    this.tag = Object.assign(new Tag(), this.data.tag);
    this.newTag = this.data.newTag;
    const allTags = this.data.allTags;

    this.tagFormGroup = this.formBuilder.group({
      name: [this.tag.name, Validators.compose(
        [this.newTag ? Validators.required : null, this.newTag ? this.nameValidator(allTags) : null]
      )],
    });
  }
  tagFormGroup: FormGroup;
  tag: Tag;
  newTag: boolean;

  dialogResult = {
    success: false,
    tag: null
  };

  ngOnInit() {

  }

  public doSave() {
    this.tag = new Tag();
    this.tag.name = this.tagFormGroup.get('name').value;

    if (this.newTag) {
      this.tagService.addTag(this.tag).subscribe(resTag => {
        if (resTag) {
          this.dialogResult.success = true;
          this.dialogResult.tag = resTag;
        }
        this.dialogRef.close(this.dialogResult);
      });
    } else {}
  }

  public doAbort() {
    this.dialogResult.success = false;
    this.dialogResult.tag = null;
    this.dialogRef.close();
  }

  nameValidator(allTags: Tag[]): ValidatorFn  {
    return (control: AbstractControl) => {
      const name = control.value;
      const condition = allTags.findIndex(t => t.name === name) > 0;
      return condition ? { nameExists: true} : null;
    };
  }


}
