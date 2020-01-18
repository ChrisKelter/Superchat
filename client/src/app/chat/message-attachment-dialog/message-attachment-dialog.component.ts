import {Component, Inject, OnInit} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialogRef} from '@angular/material/dialog';
import {FormBuilder, FormGroup, Validators} from '@angular/forms';
import {FileValidator} from 'ngx-material-file-input';
import {SystemSettingService} from '../../data/systemSettings/systemSetting.service';
import {SystemSettings} from '../../data/systemSettings/systemSettings';

@Component({
  selector: 'app-message-attachment-dialog',
  templateUrl: './message-attachment-dialog.component.html',
  styleUrls: ['./message-attachment-dialog.component.css']
})
export class MessageAttachmentDialogComponent implements OnInit {

  attachmentForm: FormGroup;
  attachment: File;
  fileSize: number;
  attachType: String[];
  attachString: String = '';

  constructor(private dialogRef: MatDialogRef<MessageAttachmentDialogComponent>,
              private formBuilder: FormBuilder,
              @Inject(MAT_DIALOG_DATA) public data) {

    this.attachment = this.data.attachment;
    this.fileSize = this.data.maxFileSize;
    this.attachType = this.data.attachType;
    this.generateFileTypeString();

  }

  ngOnInit(): void {
    console.log(this.fileSize);
    this.attachmentForm = this.formBuilder.group({
        attachment: [
          undefined,
          [Validators.required, FileValidator.maxContentSize(this.fileSize)]
        ]
      });

  }

  doSave() {
    if (!this.attachmentForm.get('attachment').hasError('maxContentSize')) {
      const attachment = this.getFile(this.attachmentForm.get('attachment').value);
      this.dialogRef.close(attachment);
    }
  }

  doAbort() {
    this.dialogRef.close(null);
  }

  private getFile(inputFile): File {
    return inputFile === null ? null : inputFile._files[0];
  }

  generateFileTypeString() {
    for (let counter = 0; counter < this.attachType.length - 1; counter++) {
      this.attachString += this.attachType[counter].toString() + ',';
    }
    this.attachString += this.attachType[this.attachType.length - 1].toString();
    console.log(this.attachString);
  }

}
