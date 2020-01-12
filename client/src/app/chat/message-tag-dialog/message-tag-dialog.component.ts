import {Component, Inject, OnInit} from '@angular/core';
import {FormBuilder, FormControl, FormGroup, Validators} from "@angular/forms";
import {ChannelService} from "../../channel/channel.service";
import {Channel, Message} from "../../channel/Channel";
import {MAT_DIALOG_DATA, MatDialogRef} from "@angular/material/dialog";
import {TagService} from "../../tags/tag.service";
import {Tag} from "../../tags/Tag";


@Component({
  selector: 'app-message-tag-dialog',
  templateUrl: './message-tag-dialog.component.html',
  styleUrls: ['./message-tag-dialog.component.css']
})
export class MessageTagDialogComponent implements OnInit{

  private message: Message
  private formGroup: FormGroup;
  tagList: Tag[] = [];
  tags = new FormControl();

  selectedTags: Tag[] = [];

    constructor(private dialogRef: MatDialogRef<MessageTagDialogComponent>,
              private formBuilder: FormBuilder,
              private tagService: TagService,
              @Inject(MAT_DIALOG_DATA) public data) {

    this.message = Object.assign(new Message(), this.data.message);

    this.formGroup = this.formBuilder.group({
        name: [this.message.text]
      }
    );
  }

  ngOnInit(): void {
      this.tagService.getAll().subscribe(tags =>{
        this.tagList = tags;
      })
  }


  doSave() {
      this.selectedTags.forEach((element)=>{
        console.log(element.name)
      })
      this.dialogRef.close(this.selectedTags);
  }

  doAbort() {
    this.dialogRef.close(null);
  }

}
