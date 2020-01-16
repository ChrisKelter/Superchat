import {Component, Inject, OnInit} from '@angular/core';
import {FormBuilder, FormGroup, Validators} from '@angular/forms';
import {Message} from '../../data/message/message';
import {MAT_DIALOG_DATA, MatDialogRef} from '@angular/material/dialog';
import {MessageService} from '../../data/message/message.service';
import {ChannelService} from '../../channel/channel.service';

@Component({
  selector: 'app-message-dialog-component',
  templateUrl: './manage-message-dialog.component.html',
  styleUrls: ['./manage-message-dialog.component.css']
})
export class ManageMessageDialogComponent implements OnInit {


  message: Message;
  dialogResult = {success: false, message: null};
  formGroup: FormGroup;

  constructor(private dialogRef: MatDialogRef<ManageMessageDialogComponent>,
              private formBuilder: FormBuilder,
              private messageService: MessageService,
              private channelService: ChannelService,
              @Inject(MAT_DIALOG_DATA) public data) {
    this.message = Object.assign(new Message(), this.data.message);

    this.formGroup = this.formBuilder.group({
        text: [this.message.text],
      }
    );
  }

  ngOnInit() {
  }

  doAbort() {
    this.dialogRef.close();
  }
  doSave() {
    this.message = new Message();
    this.message.id = this.data.message.id;
    this.message.text = this.formGroup.get('text').value;
    this.messageService.editMessage(this.message).subscribe(resMessage => {
      if (resMessage) {
        this.dialogResult.success = true;
        this.dialogResult.message = resMessage;
      }
      this.dialogRef.close(this.dialogResult);
    });
  }
  deleteMessage() {
    this.messageService.deleteMessageWithId(this.data.message.id).subscribe(deleted => {
      if (deleted) {
        console.log('Deleted message')
        this.channelService.getAllMessagesFromChannel(this.data.channel.id);
      } else {
        console.log('Could not delete Message');
      }
    });
    this.dialogRef.close();
  }

}



