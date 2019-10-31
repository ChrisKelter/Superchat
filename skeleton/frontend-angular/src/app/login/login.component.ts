import { Component, OnInit } from '@angular/core';
import {AuthService} from '../authentication/auth.service';
import {AuthData} from '../authentication/AuthData';
import {Router} from '@angular/router';
import {FormBuilder, FormGroup, Validators} from '@angular/forms';
import {Apollo} from 'apollo-angular';
import {ApolloLink} from 'apollo-link';
import {setContext} from 'apollo-link-context';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent implements OnInit {
  form: FormGroup;
  loginData: AuthData;

  constructor(private authService: AuthService,
              private router: Router,
              private formBuilder: FormBuilder,
              private apollo: Apollo
  ) {
    this.form = this.formBuilder.group({
      username: ['', Validators.required],
      password: ['', Validators.required]
    });
  }

  ngOnInit() {
  }

  doLogin(): void {
    this.form.disable();
    const username = this.form.get('username').value;
    const password = this.form.get('password').value;
    this.authService.deleteAccessToken();

    this.apollo.getClient().clearStore().then(() => {
      this.authService.login(username, password).subscribe((data: AuthData) => {
        this.loginData = data;
        if (data.success) {
          this.router.navigateByUrl('/welcome');
        } else {
          this.form.enable();
          this.form.reset();
        }
      });
    });
  }

}
