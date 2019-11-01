import {Component, Inject, OnInit} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialogRef} from '@angular/material';

/**
 * ConfirmDialogComponent creates a classic confirm dialog with 4 attributes:
 * <ul>
 *   <li>title: title of the dialog</li>
 *   <li>message: is the message to display</li>
 *   <li>confirm: value of confirm button</li>
 *   <li>cancel: value of cancel button</li>
 * </ul>
 * @author Christopher Kelter
 * @version 1.0
 */
@Component({
  selector: 'app-confirm-dialog',
  templateUrl: './confirm-dialog.component.html',
  styleUrls: ['./confirm-dialog.component.css']
})
export class ConfirmDialogComponent implements OnInit {

  constructor(
    private dialogRef: MatDialogRef<ConfirmDialogComponent>,
    @Inject(MAT_DIALOG_DATA) public data
  ) { }

  ngOnInit() {
  }

  close(confirm: boolean): void {
    this.dialogRef.close(confirm);
  }
}
