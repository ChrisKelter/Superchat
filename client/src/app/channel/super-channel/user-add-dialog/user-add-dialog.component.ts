import {Component, Inject, OnInit} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialogRef} from '@angular/material';
import {User} from '../../../data/user/user';
import {UserService} from '../../../data/user/user.service';
import {FormControl} from '@angular/forms';

@Component({
  selector: 'app-user-add-dialog',
  templateUrl: './user-add-dialog.component.html',
  styleUrls: ['./user-add-dialog.component.css']
})
export class UserAddDialogComponent implements OnInit {

  dialogResult = {success: false, users: null};
  private currentUsers: User[];
  private selectableUsers: User[];
  selectedUsers = new FormControl();

  constructor(private dialogRef: MatDialogRef<UserAddDialogComponent>, private userService: UserService,
              @Inject(MAT_DIALOG_DATA) public data) {
    this.currentUsers = this.data.currentUsers;
  }

  ngOnInit() {
    this.userService.getAllUsers().subscribe(allUsers => {
      this.selectableUsers = allUsers.filter(user => !this.currentUsers.includes(user));
    });
  }

  public doSave() {
    this.dialogRef.close(this.selectedUsers.value);
  }

}
