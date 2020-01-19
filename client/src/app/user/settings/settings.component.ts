import {Component, OnInit} from '@angular/core';
import {FormBuilder, FormGroup, Validators} from '@angular/forms';
import {CrossFieldErrorMatcher} from '../../error/CrossFieldErrorMatcher';
import {MatSnackBar} from '@angular/material';
import {UserService} from '../../data/user/user.service';
import {EmailProperty, User, UserRole} from '../../data/user/user';
import {Department} from '../../data/user/department';
import {Observable} from 'rxjs';
import {map, startWith} from 'rxjs/operators';
import {SystemSettingService} from "../../data/systemSettings/systemSetting.service";
import {SystemSettings} from "../../data/systemSettings/systemSettings";

@Component({
  selector: 'app-settings',
  templateUrl: './settings.component.html',
  styleUrls: ['./settings.component.css']
})
export class SettingsComponent implements OnInit {
  updatedPWResult;
  userDataForm: FormGroup;
  passwordForm: FormGroup;
  systemSettingsForm: FormGroup;
  errorMatcher = new CrossFieldErrorMatcher();
  currentUser: User;
  systemSettings: SystemSettings;
  availableFileTypes: string[];
  selectedFileTypes: string[];
  allDepartments: Department[] = [];
  filteredDepartments: Observable<Department[]>;
  snackBackConfig = {
    duration: 5000
  };

  constructor(
    private formBuilder: FormBuilder,
    private userService: UserService,
    private systemSettingService: SystemSettingService,
    private snackBar: MatSnackBar
  ) {
    this.initUserDataForm();
    this.initPasswordForm();
    this.initSystemSettingsForm();
  }

  private initUserDataForm() {
    this.userDataForm = this.formBuilder.group({
      firstName: [undefined, Validators.required],
      lastName: [undefined, Validators.required],
      office: [undefined, Validators.required],
      phone: [undefined, Validators.required],
      department_str: [undefined, Validators.required],
      email: [undefined, Validators.compose([Validators.required, Validators.email])],
      emailProperty: [undefined, Validators.required],
      avatar: [undefined]
    });
  }

  private initPasswordForm() {
    this.passwordForm = this.formBuilder.group({
      oldPassword: [undefined, Validators.required],
      newPassword: [undefined, Validators.required],
      newPassword2: [undefined, Validators.required]
    }, {
      validators: this.passwordValidator
    });
  }

  private initSystemSettingsForm() {
    this.systemSettingsForm = this.formBuilder.group({
      fileType: [undefined, Validators.required],
      maxFileSize: [undefined, Validators.required]
    });
  }

  ngOnInit() {
    this.loadUserData();
    this.loadDepartments();
    this.loadSystemSettings();
  }

  private loadUserData() {
    this.userService.getCurrentUser().subscribe(data => {
      this.setCurrentUser(data);
    });
  }

  private setCurrentUser(user: User) {
    this.currentUser = user;
    this.userDataForm.patchValue(this.currentUser);
    this.userDataForm.get('department_str').setValue(this.currentUser.department.name);
    this.userDataForm.get('avatar').setValue(undefined);
    this.updatedPWResult = null;
  }

  private loadDepartments() {
    this.userService.getAllDepartments().subscribe(data => this.allDepartments = data);

    this.filteredDepartments = this.userDataForm.get('department_str').valueChanges
      .pipe(
        startWith(''),
        map(value => this._filter(value))
      );
  }

  private _filter(value: string): Department[] {
    const filterValue = value.toLowerCase();
    return this.allDepartments.filter(d => d.name.toLowerCase().includes(filterValue));
  }

  public getDepartmentByName(name: string): Department {
    const index = this.allDepartments.findIndex(d => d.name === name);
    if (index >= 0) {
      return this.allDepartments[index];
    } else {
      const newD = new Department();
      newD.name = name;
      return newD;
    }
  }

  private getFile(inputFile): File {
    return inputFile === null || inputFile === undefined ? null : inputFile._files[0];
  }

  updateUser(): void {
      const updateUser = Object.assign(new User(), this.currentUser);
      updateUser.firstName = this.userDataForm.get('firstName').value;
      updateUser.lastName = this.userDataForm.get('lastName').value;
      updateUser.office  = this.userDataForm.get('office').value;
      updateUser.phone = this.userDataForm.get('phone').value;
      updateUser.department = this.getDepartmentByName(this.userDataForm.get('department_str').value);
      updateUser.email = this.userDataForm.get('email').value;
      updateUser.emailProperty = this.userDataForm.get('emailProperty').value;
      updateUser.avatar = undefined;
      const avatar = this.getFile(this.userDataForm.get('avatar').value);
      this.userService.editUser(updateUser, avatar).subscribe(res => {
          if (res) {
            this.snackBar.open('User data successfully updated', '', this.snackBackConfig);
            this.setCurrentUser(res);
            this.userService.setUpdatedUser('updated own avatar');  // send msg to menu component to load new avatar
          } else {
            this.setCurrentUser(this.currentUser);  // reset form
          }
      });
  }

  updatePassword(): void {
    this.passwordForm.disable();
    const newPassword = this.passwordForm.get('newPassword').value;
    const oldPassword = this.passwordForm.get('oldPassword').value;
    this.userService.updatePassword(oldPassword, newPassword).subscribe(res => {
      if (res) {
        this.snackBar.open('Password successfully updated', '', this.snackBackConfig);
      } else {
        this.snackBar.open('Failed to update password', '', this.snackBackConfig);
      }
      this.passwordForm.reset();
      this.passwordForm.enable();
    });
  }

  updateSystemSettings(): void {
    const updateSystemSettings = Object.assign(new SystemSettings(), this.systemSettings);
    updateSystemSettings.chosenFileTypes = this.systemSettingsForm.get('fileType').value;
    updateSystemSettings.maxUploadSize = this.systemSettingsForm.get('maxFileSize').value;
    this.systemSettingService.updateSystemSettings(updateSystemSettings).subscribe(res =>{
      if (res) {
        this.snackBar.open('System Settings successfully updated', '', this.snackBackConfig);
        this.systemSettings = res;
      } else {
        this.setCurrentUser(this.currentUser);  // reset form
      }
    })

  }

  passwordValidator(form: FormGroup) {
    const condition = form.get('newPassword').value !== form.get('newPassword2').value;
    return condition ? { passwordsDoNotMatch: true} : null;
  }

  currentUserIsAdmin(){
    if (this.currentUser.roles.includes(UserRole.ADMIN)) {
      return true;
    } else {
      return false;
    }
  }

  loadSystemSettings(){
    this.systemSettingService.getSystemSettings().subscribe(sysSet => {
      this.systemSettings = sysSet;
      this.availableFileTypes = sysSet.supportedFileTypes;
      this.selectedFileTypes = sysSet.chosenFileTypes;
      this.systemSettingsForm.get('maxFileSize').setValue(sysSet.maxUploadSize);
      console.log(this.availableFileTypes);
    });
  }

  getEmailProperties(): EmailProperty[] {
    return Object.keys(EmailProperty).map(key => EmailProperty[key]);
  }

}
