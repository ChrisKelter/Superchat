import {Component, Inject, OnInit} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialogRef} from "@angular/material/dialog";
import {FormBuilder, FormGroup, Validators} from "@angular/forms";

@Component({
  selector: 'app-message-attachment-dialog',
  templateUrl: './message-attachment-dialog.component.html',
  styleUrls: ['./message-attachment-dialog.component.css']
})
export class MessageAttachmentDialogComponent implements OnInit{

  attachmentForm: FormGroup;
  attachment: File;

  constructor(private dialogRef: MatDialogRef<MessageAttachmentDialogComponent>,
              private formBuilder: FormBuilder,
              @Inject(MAT_DIALOG_DATA) public data) {

    this.attachment = this.data.attachment;
  }

  ngOnInit(): void {
    this.attachmentForm = this.formBuilder.group({
      attachment: [undefined]
    })
  }

  doSave() {
    const attachment = this.getFile(this.attachmentForm.get('attachment').value);
    this.dialogRef.close(attachment);
  }

  doAbort() {
    this.dialogRef.close(null);
  }

  private getFile(inputFile): File {
    return inputFile === null ? null : inputFile._files[0];
  }

}
