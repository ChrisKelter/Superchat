import {Component, Inject, OnInit} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialogRef} from '@angular/material';
import {FormBuilder, FormGroup, Validators} from '@angular/forms';
import {User, UserRole} from '../../data/user/user';
import {UserService} from '../../data/user/user.service';
import {AuthService} from '../../authentication/auth.service';

/**
 * Dialog for adding and updating user data
 * @author Christopher Kelter
 * @version 1.0
 */
@Component({
  selector: 'app-manage-user-dialog',
  templateUrl: './manage-user-dialog.component.html',
  styleUrls: ['./manage-user-dialog.component.css']
})
export class ManageUserDialogComponent implements OnInit {


  constructor(private dialogRef: MatDialogRef<ManageUserDialogComponent>,
              private formBuilder: FormBuilder,
              private userService: UserService,
              private authService: AuthService,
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
      roles: [this.user.roles, Validators.required],
      avatar: [undefined]
    });

    if (!this.newUser) {
      this.userFormGroup.get('username').disable();
    }
  }
  userFormGroup: FormGroup;
  roles = Object.values(UserRole).filter(r => isNaN(Number(r)));
  user: User;
  newUser: boolean;

  dialogResult = {
    success: false,
    user: null
  };

  ngOnInit() {
  }

  /**
   * Fetches date from form and send a request to add a new user or to update existing user
   * When the request is finished the dialog will be closed
   */
  public doSave() {
    this.user = new User();
    this.user.username = this.userFormGroup.get('username').value;
    this.user.password = this.userFormGroup.get('password').value;
    this.user.firstName = this.userFormGroup.get('firstName').value;
    this.user.lastName = this.userFormGroup.get('lastName').value;
    this.user.roles = this.userFormGroup.get('roles').value;
    this.user.enabled = this.userFormGroup.get('enabled').value;
    const avatar = this.getFile(this.userFormGroup.get('avatar').value);

    if (this.newUser) {
      this.userService.addUser(this.user, avatar).subscribe(resUser => {
        if (resUser) {
          this.dialogResult.success = true;
          this.dialogResult.user = resUser;
        }
        this.dialogRef.close(this.dialogResult);
      });
    } else {
      this.userService.editUser(this.user, avatar).subscribe(resUser => {
        if (resUser) {
          this.dialogResult.success = true;
          this.dialogResult.user = resUser;
          if (resUser.username === this.authService.getUsername()) {
            this.authService.refreshAccessToken().subscribe();
          }
        }
        this.dialogRef.close(this.dialogResult);
      });
    }
  }
  private getFile(inputFile): File {
    return inputFile === null ? null : inputFile._files[0];
  }

  /**
   * Closes the dialog without saving data
   */
  public doAbort() {
    this.dialogResult.success = false;
    this.dialogResult.user = null;
    this.dialogRef.close();
  }

}
