import {Component, OnInit} from '@angular/core';
import {ActivatedRoute, ParamMap} from '@angular/router';
import {ChannelService} from '../channel.service';
import {Channel} from '../Channel';
import {allUsers} from '../../data/user/user.queries';
import {UserService} from '../../data/user/user.service';
import {delay} from 'rxjs/operators';
import {MatDialog, MatDialogConfig, MatDialogRef} from '@angular/material';
import {UserAddDialogComponent} from './user-add-dialog/user-add-dialog.component';
import {User} from '../../data/user/user';
import {SubChannelDialogComponent} from "./sub-channel-dialog/sub-channel-dialog.component";

@Component({
  selector: 'app-super-channel',
  templateUrl: './super-channel.component.html',
  styleUrls: ['./super-channel.component.css']
})
export class SuperChannelComponent implements OnInit {
  private channel: Channel;
  private loading = true;
  private dialogConfig = new MatDialogConfig();

  constructor(private route: ActivatedRoute,
              private channelService: ChannelService,
              private userService: UserService,
              private dialog: MatDialog) {
  }

  ngOnInit() {
    this.loadChannel();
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
}
