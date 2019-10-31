import {Component, OnInit} from '@angular/core';
import {AuthService} from '../authentication/auth.service';
import {UserService} from '../data/user/user.service';
import {User} from '../data/user/user';

/**
 * WelcomeComponent page after successfully logged in
 */
@Component({
  selector: 'app-welcome',
  templateUrl: './welcome.component.html',
  styleUrls: ['./welcome.component.css']
})
export class WelcomeComponent implements OnInit {
  currentUser: User;

  constructor(private userService: UserService,
              private authService: AuthService
  ) { }

  ngOnInit() {
    this.userService.getCurrentUser().subscribe(res => this.currentUser = res);
  }
}
