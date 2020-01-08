import {Component, Inject, OnInit} from '@angular/core';
import {Channel} from '../Channel';
import {MAT_DIALOG_DATA, MatDialogRef} from '@angular/material';
import {FormBuilder, FormGroup, Validators} from '@angular/forms';
import {ChannelService} from '../channel.service';

@Component({
  selector: 'app-manage-channel-dialog',
  templateUrl: './manage-channel-dialog.component.html',
  styleUrls: ['./manage-channel-dialog.component.css']
})
export class ManageChannelDialogComponent implements OnInit {

  formGroup: FormGroup;
  channel: Channel;
  isNew: boolean;
  dialogResult = {success: false, channel: null};

  constructor(private dialogRef: MatDialogRef<ManageChannelDialogComponent>,
              private formBuilder: FormBuilder,
              private channelService: ChannelService,
              @Inject(MAT_DIALOG_DATA) public data) {
    this.channel = Object.assign(new Channel(), this.data.channel);
    this.isNew = this.data.isNew;

    this.formGroup = this.formBuilder.group({
        name: [this.channel.name, Validators.compose([this.isNew ? Validators.required : null])],
        isPublic: [this.channel.isPublic, Validators.compose([Validators.required])],
        isBlocked: [this.channel.isBlocked, Validators.compose([Validators.required])],
      }
    );

    if (this.isNew) {
      this.formGroup.get('isPublic').setValue(true);
      this.formGroup.get('isBlocked').setValue(false);
    }
  }

  ngOnInit() {
  }

  public doSave() {
    this.channel = new Channel();
    this.channel.id = this.data.channel.id;
    this.channel.name = this.formGroup.get('name').value;
    this.channel.isPublic = this.formGroup.get('isPublic').value;
    this.channel.isBlocked = this.formGroup.get('isBlocked').value;

    if (this.isNew) {
      this.channelService.addChannel(this.channel).subscribe(resChannel => {
        if (resChannel) {
          this.dialogResult.success = true;
          this.dialogResult.channel = resChannel;
        }
        this.dialogRef.close(this.dialogResult);
      });
    } else {
      this.channelService.editChannel(this.channel).subscribe(resChannel => {
        if (resChannel) {
          this.dialogResult.success = true;
          this.dialogResult.channel = resChannel;
        }
        this.dialogRef.close(this.dialogResult);
      });
    }
  }

  doAbort() {
    this.dialogResult.success = false;
    this.dialogResult.channel = null;
    this.dialogRef.close(this.dialogResult);
  }
}
