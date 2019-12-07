import {Component, OnInit} from '@angular/core';
import {ChannelService} from '../channel/channel.service';
import {Channel} from '../channel/Channel';
import {Router} from '@angular/router';

@Component({
  selector: 'app-invitations',
  templateUrl: './invitations.component.html',
  styleUrls: ['./invitations.component.css']
})
export class InvitationsComponent implements OnInit {

  channels: Channel[] = [];

  constructor(private channelService: ChannelService, private router: Router) {
  }

  ngOnInit() {
    console.warn("Subscribing to invitations");
    this.channelService.getInvitations()
      .subscribe(invitedChannels => this.channels = (invitedChannels));
  }

  doJoin(channel: Channel) {
    this.channelService.joinChannel(channel).subscribe(c => {
        if (c) {
          this.router.navigate(['channel', c.id]);
        }
      }
    );
  }
}
