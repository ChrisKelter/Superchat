import {Component, OnInit} from '@angular/core';
import {ChannelService} from '../channel/channel.service';
import {UserService} from '../data/user/user.service';

@Component({
  selector: 'app-invitations',
  templateUrl: './invitations.component.html',
  styleUrls: ['./invitations.component.css']
})
export class InvitationsComponent implements OnInit {

  channels = [];

  constructor(private channelService: ChannelService) {
  }

  ngOnInit() {
    this.channelService.getInvitations().subscribe(value => {
        console.warn(value);
        this.channels.push(value);
      }
    );
  }

}
