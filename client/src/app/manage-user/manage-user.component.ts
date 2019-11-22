import {Component, OnInit, ViewChild} from '@angular/core';
import {MatTableDataSource} from '@angular/material/table';
import {MatSnackBar} from '@angular/material/snack-bar';
import {MatDialog, MatDialogConfig} from '@angular/material/dialog';
import {MatPaginator} from '@angular/material/paginator';
import {MatSort} from '@angular/material/sort';
import {UserService} from '../data/user/user.service';
import {User} from '../data/user/user';
import {ConfirmDialogComponent} from '../confirm-dialog/confirm-dialog.component';
import {ManageUserDialogComponent} from './manage-user-dialog/manage-user-dialog.component';

/**
 * ManageUserComponent for managing users
 * @author Christopher Kelter
 * @version 1.0
 */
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
  dataSource: MatTableDataSource<User>;
  displayedColumns: string[] = ['username', 'firstName', 'lastName', 'action'];
  @ViewChild(MatPaginator, {static: true}) paginator: MatPaginator;
  @ViewChild(MatSort, {static: true}) sort: MatSort;
  allUsers: User[];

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
      this.allUsers = users;
      this.dataSource.data = users;
      this.dataSource.paginator = this.paginator;
      this.dataSource.sort = this.sort;
    });
  }

  public filterUsers(value: string) {
    this.dataSource.filter = value.trim().toLowerCase();

    if (this.dataSource.paginator) {
      this.dataSource.paginator.firstPage();
    }
  }

  public openAddUser() {
    const newUser = new User();
    this.dialogConfig.data = {
      user: newUser,
      newUser: true,
      allUsers: this.allUsers
    };

    const dialogRef = this.dialog.open(ManageUserDialogComponent, this.dialogConfig);
    dialogRef.afterClosed().subscribe(saveResult => {
      if (saveResult && saveResult.success) {
        this.dataSource.data.push(saveResult.user);
        this.dataSource._updateChangeSubscription();
        this.snackBar.open('Added new user successfully', '', this.snackBackConfig);
      } else if(saveResult) {
        this.snackBar.open('Failed to add user', '', this.snackBackConfig);
      }
    });
  }

  public openEditUser(editUser: User) {
    this.dialogConfig.data = {
      user: editUser,
      newUser: false,
      allUsers: this.allUsers
    };

    const dialogRef = this.dialog.open(ManageUserDialogComponent, this.dialogConfig);
    dialogRef.afterClosed().subscribe(saveResult => {
      if (saveResult && saveResult.success) {
        this.replaceUser(saveResult.user);
        this.snackBar.open('Updated user successfully', '', this.snackBackConfig);
      } else if (saveResult) {
        this.snackBar.open('Failed to update user', '', this.snackBackConfig);
      }
    });
  }

  private replaceUser(user: User) {
    const index = this.dataSource.data.findIndex(p => p.username === user.username);
    this.dataSource.data[index] = user;
    this.dataSource._updateChangeSubscription();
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
    const index = this.dataSource.data.findIndex(p => p.username === user.username);
    if (index >= 0) {
      this.dataSource.data.splice(index, 1);
      this.dataSource._updateChangeSubscription();
    } else {
      this.snackBar.open('Failed to remove user from table, please refresh page', '', this.snackBackConfig);
    }
  }

}
