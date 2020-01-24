import {Component, OnInit} from '@angular/core';
import {ActivatedRoute, ParamMap, Router} from '@angular/router';
import {ChannelService} from '../channel.service';
import {Channel} from '../Channel';
import {UserService} from '../../data/user/user.service';
import {MatDialog, MatDialogConfig, MatDialogRef} from '@angular/material';
import {UserAddDialogComponent} from './user-add-dialog/user-add-dialog.component';
import {User} from '../../data/user/user';
import {SubChannelDialogComponent} from "./sub-channel-dialog/sub-channel-dialog.component";
import {ConfirmDialogComponent} from "../../confirm-dialog/confirm-dialog.component";
import {ManageChannelDialogComponent} from "../manage-channel-dialog/manage-channel-dialog.component";

@Component({
  selector: 'app-super-channel',
  templateUrl: './super-channel.component.html',
  styleUrls: ['./super-channel.component.css']
})
export class SuperChannelComponent implements OnInit {
  private channel: Channel;
  private currentUser: User;
  private loading = true;
  private dialogConfig = new MatDialogConfig();

  constructor(private route: ActivatedRoute,
              private channelService: ChannelService,
              private userService: UserService,
              private dialog: MatDialog,
              private router: Router) {
  }

  ngOnInit() {
    this.loadChannel();
    this.loadCurrentUser();
  }

  private loadChannel() {
    this.route.paramMap.subscribe(
      (params: ParamMap) => {
        const id: number = +params.get('id');
        this.channelService.getById(id).subscribe(channel => {
            this.channel = channel;
            this.loading = false;
          }
        );
      });
  }

  inviteUser() {
    this.dialogConfig.data = {currentUsers: this.channel.invited.concat(this.channel.users)};
    const dialogRef: MatDialogRef<UserAddDialogComponent, User[]> = this.dialog.open(UserAddDialogComponent, this.dialogConfig);
    dialogRef.afterClosed().subscribe(dialogResult => {
      if (dialogResult && dialogResult.length > 0) {
        this.channelService.invite(this.channel.id, dialogResult).subscribe(queryResult => {
          console.log(queryResult);
          this.loadChannel();
        });
      }
    });
  }

  addModerator() {
    this.dialogConfig.data = {currentUsers: this.channel.moderators, potentialUsers: this.channel.users};
    const dialogRef: MatDialogRef<UserAddDialogComponent, User[]> = this.dialog.open(UserAddDialogComponent, this.dialogConfig);
    dialogRef.afterClosed().subscribe(dialogResult => {
      if (dialogResult && dialogResult.length > 0) {
        this.channelService.addModerators(this.channel.id, dialogResult).subscribe(queryResult => {
          console.log(queryResult);
          this.loadChannel();
        });
      }
    });
  }

  unInvite(toUninvite: User) {
    this.channelService.unInvite(this.channel.id, [toUninvite]).subscribe(queryResult => {
      console.log(queryResult);
      this.loadChannel();
    });
  }

  removeModerator(toRemove: User) {
    const dialogConfig = new MatDialogConfig();
    dialogConfig.width = '500px';
    dialogConfig.maxHeight = '600px';
    dialogConfig.data = {
      title: 'Remove',
      message: 'Do you want to remove the Moderator  \'' + toRemove.username + '\'?',
      confirm: 'YES',
      cancel: 'NO'
    };

    const dialogRef = this.dialog.open(ConfirmDialogComponent, dialogConfig);
    dialogRef.afterClosed().subscribe(confirmed => {
      if (confirmed) {
        this.channelService.removeModerators(this.channel.id, [toRemove]).subscribe(removed => {
          if (removed) {
            console.log('Removed successfully');
            this.loadChannel();
          } else {
            console.log('Could not remove');
          }
        });
      }
    });
  }

  removeUser(toRemove: User) {
    const dialogConfig = new MatDialogConfig();
    dialogConfig.width = '500px';
    dialogConfig.maxHeight = '600px';
    dialogConfig.data = {
      title: 'Remove',
      message: 'Do you want to remove the User  \'' + toRemove.username + '\'?',
      confirm: 'YES',
      cancel: 'NO'
    };

    const dialogRef = this.dialog.open(ConfirmDialogComponent, dialogConfig);
    dialogRef.afterClosed().subscribe(confirmed => {
      if (confirmed) {
        this.channelService.removeUsers(this.channel.id, [toRemove]).subscribe(removed => {
          if (removed) {
            console.log('Removed successfully');
            this.loadChannel();
          } else {
            console.log('Could not remove');
          }
        });
      }
    });
  }

  addSubChannel() {
    this.dialogConfig.data = {name: ""};
    const dialogRef: MatDialogRef<SubChannelDialogComponent, string> = this.dialog.open(SubChannelDialogComponent, this.dialogConfig);
    dialogRef.afterClosed().subscribe(name => {
      if (name && name.length > 0) {
        this.channelService.addSubChannel(this.channel.id, name).subscribe(queryResult => {
          console.log(queryResult);
          this.loadChannel();
        });
      }
    });
  }


  doJoinChannel() {
    this.channelService.joinChannel(this.channel).subscribe(c => {
        if (c) {
          this.loadChannel();
        }
      }
    );
  }

  isModeratorOfChannel(): boolean {
    return this.channel.moderators.some(moderator => moderator.username === this.currentUser.username)
  }

  canJoinChannel():boolean{
    return (this.channel == null || this.currentUser == null || this.channel.isPublic || this.channel.isBlocked)
      ? false
      : !this.channel.users.some(user => user.username === this.currentUser.username);
  }

  private loadCurrentUser() {
    this.userService.getCurrentUser().subscribe(res => {
      this.currentUser = res;
    });
  }

  navigateToChannel = (channel: Channel): void => {
    this.router.navigate(['channel', channel.id]);
  };

  openEdit(channel: Channel) {
    this.dialogConfig.data = {
      channel,
      newUser: false
    };

    const dialogRef = this.dialog.open(ManageChannelDialogComponent, this.dialogConfig);
    dialogRef.afterClosed().subscribe(saveResult => {
      if (saveResult && saveResult.success) {
        this.loadChannel();
      }
    });
  }
}
