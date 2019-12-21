import {AfterContentInit, AfterViewChecked, AfterViewInit, ChangeDetectorRef, Component, OnInit, ViewChild} from '@angular/core';
import {STEPPER_GLOBAL_OPTIONS} from '@angular/cdk/stepper';
import {MatHorizontalStepper, MatSnackBar, MatStepper} from '@angular/material';
import {ActivatedRoute} from '@angular/router';
import {FormBuilder, FormGroup, Validators} from '@angular/forms';
import {RECAPTCHA_SITE_KEY} from '../app.config';
import {ReCaptchaV3Service, ScriptService} from 'ngx-captcha';
import {AuthService} from '../authentication/auth.service';
import {absoluteFromSourceFile} from '@angular/compiler-cli/src/ngtsc/file_system';
import {CrossFieldErrorMatcher} from '../error/CrossFieldErrorMatcher';

@Component({
  selector: 'app-reset-password',
  templateUrl: './reset-password.component.html',
  styleUrls: ['./reset-password.component.css'],
  providers: [{
    provide: STEPPER_GLOBAL_OPTIONS, useValue: {displayDefaultIndicatorType: false}
  }]
})
export class ResetPasswordComponent implements OnInit, AfterViewInit  {
  @ViewChild('stepper', {static: false}) stepper: MatStepper;
  siteKey = RECAPTCHA_SITE_KEY;
  errorMatcher = new CrossFieldErrorMatcher();
  token: string;
  formUsername: FormGroup;
  formPassword: FormGroup;
  recaptcha: any = null;
  initError: boolean;
  requestError: boolean;
  resetTokenExists: boolean;

  constructor(private route: ActivatedRoute,
              private builder: FormBuilder,
              private reCaptchaV3Service: ReCaptchaV3Service,
              private scriptService: ScriptService,
              private authService: AuthService,
              private snackBar: MatSnackBar,
              private cdRef: ChangeDetectorRef) {
    this.formUsername = builder.group({
      username: [undefined, Validators.required]
    });

    this.formPassword = builder.group({
      password: [undefined, Validators.required],
      passwordRepeat: [undefined, Validators.required]
    }, {
      validators: this.passwordValidator
    });
  }

  ngOnInit() {
    this.token = this.route.snapshot.paramMap.get('token');
    if (this.token) {
      this.authService.passwordRestTokenExists(this.token).subscribe(res => {
        this.resetTokenExists = res;
      });
    }
  }

  ngAfterViewInit() {
    if (this.token) {
      this.stepper.next();
      console.log('TEST');
      this.cdRef.detectChanges(); // Bugfix: expression has changed after it was checked
    }
  }

  goBackToStart() {
    this.token = null;
    this.stepper.previous();
  }

  initResetPassword(): void {
    this.formUsername.disable();
    this.initError = false;
    this.scriptService.cleanup();
    this.reCaptchaV3Service.execute(this.siteKey, 'homepage', (token) => {
      console.log('This is your token: ', token);
      this.sendInitResetPasswordRequest(token);
    }, {
      useGlobalDomain: false // optional
    });
  }

  private sendInitResetPasswordRequest(recaptchaToken): void {
    const username = this.formUsername.get('username').value;
    this.authService.initResetPassword(username, recaptchaToken).subscribe(res => {
      if (!res) {
        this.initError = true;
        this.formUsername.reset();
      } else {
        this.snackBar.open('An email with further instructions has been sent.');
      }
      this.formUsername.enable();
    });
  }

  sendResetPasswordRequest() {
    this.formPassword.disable();
    this.requestError = false;
    const password = this.formPassword.get('password').value;
    const passwordRepeat = this.formPassword.get('passwordRepeat').value;
    if (password === passwordRepeat) {
      this.authService.resetPassword(password, this.token).subscribe(res => {
        if (res) {
          this.stepper.next();
        } else {
          console.log('DISPLAY error');
        }
      });
    }
  }

  passwordValidator(form: FormGroup) {
    const condition = form.get('password').value !== form.get('passwordRepeat').value;
    return condition ? { passwordsDoNotMatch: true} : null;
  }
}
