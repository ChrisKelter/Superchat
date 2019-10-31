import {Component, OnInit} from '@angular/core';
import {AuthService} from '../../authentication/auth.service';
import {ActivatedRoute} from '@angular/router';
import {UserService} from '../../data/user/user.service';
import {User} from '../../data/user/user';

/**
 * AccessDeniedComponent for displaying access denied page
 */
@Component({
  selector: 'app-access-denied',
  templateUrl: './access-denied.component.html',
  styleUrls: ['./access-denied.component.css']
})
export class AccessDeniedComponent implements OnInit {
  requestedUrl: string;
  currentUser: User;

  constructor(private authService: AuthService,
              private activatedRoute: ActivatedRoute,
              private userService: UserService
  ) { }

  ngOnInit() {
    this.activatedRoute.queryParams.subscribe(params => {
      this.requestedUrl = params.returnUrl;
    });

    this.userService.getCurrentUser().subscribe(res => this.currentUser = res);
  }

}
