import {Component, Inject, OnInit} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialogRef} from '@angular/material';
import {FormBuilder, FormGroup, Validators} from '@angular/forms';
import {User} from '../../data/user/user';
import {UserService} from '../../data/user/user.service';

@Component({
  selector: 'app-manage-user-dialog',
  templateUrl: './manage-user-dialog.component.html',
  styleUrls: ['./manage-user-dialog.component.css']
})
export class ManageUserDialogComponent implements OnInit {
  userFormGroup: FormGroup;
  roles = ['ADMIN', 'TEACHER', 'STUDENT'];
  user: User;
  newUser: boolean;

  dialogResult = {
    success: false,
    user: null
  };


  constructor(private dialogRef: MatDialogRef<ManageUserDialogComponent>,
              private formBuilder: FormBuilder,
              private userService: UserService,
              @Inject(MAT_DIALOG_DATA) public data
  ) {
    this.user = Object.assign(new User(), this.data.user);
    this.newUser = this.data.newUser;
    this.userFormGroup = this.formBuilder.group({
      username: [this.user.username, Validators.compose([this.newUser ? Validators.required : null])],
      password: [undefined, Validators.compose([this.newUser ? Validators.required : null])],
      enabled: [this.user.enabled, Validators.required],
      firstName: [this.user.firstName, Validators.required],
      lastName: [this.user.lastName, Validators.required],
      roles: [this.user.roles, Validators.required]
    });

    if (!this.newUser) {
      this.userFormGroup.get('username').disable();
    }
  }

  ngOnInit() {
  }

  public doSave() {
      this.user.username = this.userFormGroup.get('username').value;
      this.user.password = this.userFormGroup.get('password').value;
      this.user.firstName = this.userFormGroup.get('firstName').value;
      this.user.lastName = this.userFormGroup.get('lastName').value;
      this.user.roles = String(this.userFormGroup.get('roles').value).split(',');
      this.user.enabled = this.userFormGroup.get('enabled').value;

      if (this.newUser) {
          this.userService.addUser(this.user).subscribe(resUser => {
            if (resUser) {
              this.dialogResult.success = true;
              this.dialogResult.user = resUser;
            } else {
              this.dialogResult.success = false;
              this.dialogResult.user = null;
            }

            this.dialogRef.close(this.dialogResult);
          });
      } else {
        this.userService.editUser(this.user).subscribe(resUser => {
          if (resUser) {
            this.dialogResult.success = true;
            this.dialogResult.user = resUser;
          } else {
            this.dialogResult.success = false;
            this.dialogResult.user = null;
          }

          this.dialogRef.close(this.dialogResult);
        });
      }
  }

  public doAbort() {
    this.dialogResult.success = false;
    this.dialogResult.user = null;
    this.dialogRef.close();
  }

}
