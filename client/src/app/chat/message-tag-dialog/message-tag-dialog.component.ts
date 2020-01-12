import {Component, Inject, OnInit} from '@angular/core';

import {Message} from "../../channel/Channel";
import {MAT_DIALOG_DATA, MatDialogRef} from "@angular/material/dialog";
import {TagService} from "../../tags/tag.service";
import {Tag} from "../../tags/Tag";
import {FormControl} from "@angular/forms";


@Component({
  selector: 'app-message-tag-dialog',
  templateUrl: './message-tag-dialog.component.html',
  styleUrls: ['./message-tag-dialog.component.css']
})
export class MessageTagDialogComponent implements OnInit{

  tagList: Tag[] = [];
  selectedTags: Tag[] = [];

    constructor(private dialogRef: MatDialogRef<MessageTagDialogComponent>,
              private tagService: TagService,
              @Inject(MAT_DIALOG_DATA) public data) {

    this.selectedTags = this.data.tags;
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
