import { Component, OnInit } from '@angular/core';
import {MatDialogConfig, MatSnackBar, MatTableDataSource} from '@angular/material';
import {UserService} from '../data/user/user.service';
import {User} from '../data/user/user';
import {ConfirmDialogComponent} from '../confirm-dialog/confirm-dialog.component';
import {MatDialog} from '@angular/material/dialog';
import {ManageUserDialogComponent} from './manage-user-dialog/manage-user-dialog.component';

@Component({
  selector: 'app-manage-user',
  templateUrl: './manage-user.component.html',
  styleUrls: ['./manage-user.component.css']
})
export class ManageUserComponent implements OnInit {
  snackBackConfig = {
    duration: 5000
  };
  dialogConfig = new MatDialogConfig();
  dataSource;
  users: User[];
  displayedColumns: string[] = ['username', 'firstname', 'lastname', 'action'];

  constructor(
    private userService: UserService,
    private dialog: MatDialog,
    private snackBar: MatSnackBar
  ) {
    this.dataSource = new MatTableDataSource();
    this.dialogConfig.width = '500px';
    this.dialogConfig.maxHeight = '80vh';
  }

  ngOnInit() {
    this.loadUsers();
  }

  public loadUsers() {
    this.userService.getAllUsers().subscribe(users => {
      this.users = users;
      this.dataSource.data = this.users;
    });
  }

  public openAddUser() {
    const newUser = new User();
    this.dialogConfig.data = {
      user: newUser,
      newUser: true
    };

    const dialogRef = this.dialog.open(ManageUserDialogComponent, this.dialogConfig);
    dialogRef.afterClosed().subscribe(saveResult => {
      if (saveResult.success) {
        this.users.push(saveResult.user);
        this.dataSource.data = this.users;
        this.snackBar.open('Added new user successfully', '', this.snackBackConfig);
      } else {
        this.snackBar.open('Failed to add user', '', this.snackBackConfig);
      }
    });
  }

  public openEditUser(editUser: User) {
    this.dialogConfig.data = {
      user: editUser,
      newUser: false
    };

    const dialogRef = this.dialog.open(ManageUserDialogComponent, this.dialogConfig);
    dialogRef.afterClosed().subscribe(saveResult => {
      if (saveResult && saveResult.success) {
        this.replaceUser(saveResult.user);
        this.dataSource.data = this.users;
        this.snackBar.open('Updated user successfully', '', this.snackBackConfig);
      } else if (saveResult) {
        this.snackBar.open('Failed to update user', '', this.snackBackConfig);
      }
    });
  }

  private replaceUser(user: User) {
    const index = this.users.findIndex(p => p.username === user.username);
    this.users[index] = user;
  }

  public doDelete(user: User) {
    const dialogConfig = new MatDialogConfig();
    dialogConfig.width = '500px';
    dialogConfig.maxHeight = '600px';
    dialogConfig.data = {
      title: 'Delete',
      message: 'Do you want to delete the user with username \'' + user.username + '\'?',
      confirm: 'YES',
      cancel: 'NO'
    };

    const dialogRef = this.dialog.open(ConfirmDialogComponent, dialogConfig);
    dialogRef.afterClosed().subscribe(confirmResult => {
      if (confirmResult) {
        this.userService.deleteUser(user).subscribe(deleteResult => {
          if (deleteResult) {
            this.removeUser(user);
            this.snackBar.open('User successfully deleted', '', this.snackBackConfig);
          } else {
            this.snackBar.open('Failed to delete user', '', this.snackBackConfig);
          }
        });
      }
    });
  }

  private removeUser(user: User) {
    const index = this.users.indexOf(user);
    if (index >= 0) {
      this.users.splice(index, 1);
      this.dataSource = this.users;
    }
  }

}
