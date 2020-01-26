import {Component, OnInit} from '@angular/core';
import {AuthService} from '../authentication/auth.service';
import {AuthData} from '../authentication/AuthData';
import {ActivatedRoute, Router} from '@angular/router';
import {FormBuilder, FormGroup, Validators} from '@angular/forms';
import {Apollo} from 'apollo-angular';

/**
 * LoginComponent for login user
 * @author Christopher Kelter
 * @version 1.0
 */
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
              private apollo: Apollo,
              private route: ActivatedRoute
  ) {
    this.form = this.formBuilder.group({
      username: ['', Validators.required],
      password: ['', Validators.required]
    });
  }

  ngOnInit() {
    if (this.authService.isAuthenticated()) {
      this.navigate();
    }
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
          this.navigate();
        } else {
          this.form.enable();
          this.form.reset();
        }
      });
    });
  }

  private navigate() {
    this.route.queryParams.subscribe(params => {
      const returnUrl = params.returnUrl;
      const url = returnUrl != null && returnUrl !== '/' ? returnUrl : '/welcome';
      // refresh page, so that apollo auth gets reinitialized
      this.router.navigateByUrl(url).then(window.location.reload);
    });
  }
}
