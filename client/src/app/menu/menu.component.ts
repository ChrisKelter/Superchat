import {Component, OnDestroy, OnInit} from '@angular/core';
import {BreakpointObserver, Breakpoints} from '@angular/cdk/layout';
import {Observable} from 'rxjs';
import {map, shareReplay} from 'rxjs/operators';
import {User} from '../data/user/user';
import {AuthService} from '../authentication/auth.service';
import {UserService} from '../data/user/user.service';
import {ActivatedRoute, Router} from '@angular/router';
import {DEFAULT_PROFILE_IMG, SERVER_URL} from '../app.config';
import {ChannelService} from "../channel/channel.service";
import {Channel} from "../channel/Channel";

@Component({
  selector: 'app-menu',
  templateUrl: './menu.component.html',
  styleUrls: ['./menu.component.css']
})
export class MenuComponent implements OnInit, OnDestroy {

  isHandset$: Observable<boolean> = this.breakpointObserver.observe(Breakpoints.Handset)
    .pipe(
      map(result => result.matches),
      shareReplay()
    );


  currentUser: User;
  avatar = DEFAULT_PROFILE_IMG;
  subscription;
  notificationCount = '0';
  channelList: Channel[];
  search = "";


  constructor(
    private breakpointObserver: BreakpointObserver,
    private authService: AuthService,
    private userService: UserService,
    private channelService: ChannelService,
    private router: Router,
    private activatedRoute: ActivatedRoute,
  ) {
    // if own userData has been changed load new userData
    this.subscription = this.userService.getUpdatedUser().subscribe(() => {
      console.log("current user changed => subscribing to channelupdates and invitations");
      this.loadCurrentUser();
    });
  }

  ngOnInit() {
    this.addStyleForMenu();
    this.loadCurrentUser();
    this.channelService.getInvitationSubscription().subscribe(res => {
      this.notificationCount = String(res.length)
    });
    this.loadChannels();
    this.channelService.getChannelSubscription().subscribe(() => {
      this.channelService.getAll().subscribe(refreshedChannels => {
        this.channelList = refreshedChannels
      });
    })
  }

  ngOnDestroy(): void {
    this.subscription.unsubscribe();
  }

  private loadCurrentUser() {
    this.userService.getCurrentUser().subscribe(res => {
      this.currentUser = res;
      if (this.currentUser.avatar) {
        this.avatar = SERVER_URL + '/file/' + this.currentUser.avatar;
      }

      console.log("user changed. subscribing to channelupdates");

      this.channelService.getChannelSubscription().subscribe(() => {
        this.channelService.getAll().subscribe(refreshedChannels => {
          this.channelList = refreshedChannels
        });
      });
      this.channelService.getInvitationSubscription().subscribe(res => {
        this.notificationCount = String(res.length)
      });
    });
  }
  doLogout() {
    this.authService.logout().then(() => {
      this.router.navigateByUrl('/login');
    });
  }


  addStyleForMenu() {
    const css = '.mat-expansion-panel-body {\n' +
      '  padding: 0 0 0 24px!important;\n' +
      '}';
    const head = document.getElementsByTagName('head')[0];
    const style = document.createElement('style');
    style.appendChild(document.createTextNode(css));
    head.appendChild(style);
  }

  openNotifications() {
    this.router.navigate(['invitations'])
  }

  private loadChannels() {
    this.channelService.getAll().subscribe(refreshedChannels => {
      this.channelList = refreshedChannels
    });
  }
  startChat = (channel: Channel): void => {
    this.router.navigate(['chat', channel.id]);
  };
}
