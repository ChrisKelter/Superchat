import {Component, Inject, OnInit} from '@angular/core';
import {CrossFieldErrorMatcher} from '../../error/CrossFieldErrorMatcher';
import {MAT_DIALOG_DATA, MatDialogRef} from '@angular/material';
import {AbstractControl, FormBuilder, FormGroup, ValidatorFn, Validators} from '@angular/forms';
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
    this.originTags = this.data.originTags;

    this.tagFormGroup = this.formBuilder.group({
      name: [this.tag.name, Validators.compose(
        [this.newTag ? Validators.required : null, this.newTag ? this.nameValidator(allTags) : null]
      )],
      alias: [this.tag.isAlias],
      aliasOf: [this.tag.aliasOf],
    });

    if (!this.newTag) {
      this.tagFormGroup.get('name').disable();
    }

    this.originTags = this.originTags.filter(tag => !(tag.id === this.tag.id));
  }
  tagFormGroup: FormGroup;
  tag: Tag;
  newTag: boolean;
  originTags: Tag[];
  dialogResult = {
    success: false,
    tag: null
  };

  ngOnInit() {

  }

  public doSave() {
    this.tag = new Tag();
    this.tag.name = this.tagFormGroup.get('name').value;
    this.tag.isAlias = this.tagFormGroup.get('alias').value;

    if (this.newTag) {
      this.tagService.addTag(this.tag).subscribe(resTag => {
        if (resTag) {
          this.dialogResult.success = true;
          this.dialogResult.tag = resTag;
        }
        this.dialogRef.close(this.dialogResult);
      });
    } else if (this.tag.isAlias) {
      const originTag = this.tagFormGroup.get('aliasOf').value;
      this.tagService.combineTags(originTag, this.data.tag).subscribe(res => {
        if (res) {
          this.dialogResult.success = true;
          this.dialogResult.tag = null;
        }
        this.dialogRef.close(this.dialogResult);
      });
    }
  }

  public doAbort() {
    this.dialogResult.success = false;
    this.dialogResult.tag = null;
    this.dialogRef.close();
  }

  nameValidator(allTags: Tag[]): ValidatorFn  {
    return (control: AbstractControl) => {
      const name = control.value;
      const regex = new RegExp('#[^ ]+');
      const condition = allTags.findIndex(t => t.name === name) > 0 || !regex.test(name);
      return (condition) ? { nameExists: true} : null;
    };
  }
}
