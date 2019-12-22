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
  private currentUsers: User[];
  private selectableUsers: User[];
  private potentialUsers: User[];
  selectedUsers = new FormControl();

  constructor(private dialogRef: MatDialogRef<UserAddDialogComponent>, private userService: UserService,
              @Inject(MAT_DIALOG_DATA) public data) {
    this.currentUsers = this.data.currentUsers;
    this.potentialUsers = this.data.potentialUsers
  }

  ngOnInit() {
    if (this.potentialUsers) {
      this.selectableUsers = this.potentialUsers.filter(u => !this.currentUsers.map(cu => cu.username).includes(u.username))
    } else {
      this.userService.getAllUsers().subscribe(allUsers => {
        this.potentialUsers = allUsers;
        this.selectableUsers = this.potentialUsers.filter(u => !this.currentUsers.map(cu => cu.username).includes(u.username))
      })
    }
  }

  public doSave() {
    this.dialogRef.close(this.selectedUsers.value);
  }

}
