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

  tagFormGroup: FormGroup;
  tag: Tag;
  aliases: Tag[];
  newTag: boolean;
  originTags: Tag[];
  dialogResult = {
    success: false,
    tag: null
  };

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
      name: [this.tag.name, this.newTag ? this.nameValidator(allTags) : null],
      alias: [this.tag.isAlias],
      aliasOf: [this.tag.aliasOf],
    });

    this.originTags = this.originTags.filter(tag => !(tag.id === this.tag.id));

    if (!this.newTag) {
      this.tagFormGroup.get('name').disable();
    }
  }

  ngOnInit() {
    this.tagService.getAllAliasesForTag(this.tag).subscribe(tags => {
      this.aliases = tags;
      if (this.aliases.length > 0) {
        this.tagFormGroup.get('alias').disable();
      }
    });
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
      const originTagId = this.tagFormGroup.get('aliasOf').value;
      const originTag = this.originTags.find(tag => tag.name === originTagId)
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
