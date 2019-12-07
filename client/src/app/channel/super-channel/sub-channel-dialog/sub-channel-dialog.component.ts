import {Component, Inject, OnInit} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialogRef} from "@angular/material/dialog";

export class SubChannelDialogData {
  name:String
}

@Component({
  selector: 'app-sub-channel-dialog',
  templateUrl: './sub-channel-dialog.component.html',
  styleUrls: ['./sub-channel-dialog.component.css']
})
export class SubChannelDialogComponent implements OnInit {

  constructor(
    public dialogRef: MatDialogRef<SubChannelDialogComponent>,
    @Inject(MAT_DIALOG_DATA) public data: SubChannelDialogData) {
  }

  ngOnInit() {
  }

  onClose():void{
    this.dialogRef.close();
  }

}
