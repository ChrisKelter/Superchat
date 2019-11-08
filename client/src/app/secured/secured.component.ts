import {Component, OnInit} from '@angular/core';
import {AuthService} from '../authentication/auth.service';
import {Router} from '@angular/router';
import {User} from '../data/user/user';
import {UserService} from '../data/user/user.service';

/**
 * SecuredComponent for displaying secured resources
 * @author Christopher Kelter
 * @version 1.0
 */
@Component({
  selector: 'app-secured',
  templateUrl: './secured.component.html',
  styleUrls: ['./secured.component.css']
})
export class SecuredComponent implements OnInit {
  currentUser: User;

  constructor(
    private authService: AuthService,
    private userService: UserService,
    private router: Router
  ) {
  }

  ngOnInit() {
    this.userService.getCurrentUser().subscribe(res => {
      this.currentUser = res;
    });
  }

  doLogout() {
    this.authService.logout().then(() => {
      this.router.navigateByUrl('/login');
    });
  }

}
