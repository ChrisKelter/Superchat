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
     this.loadInvitations();
    this.loadInvitationSubscription()
  }

  private loadInvitations() {
    this.channelService.getInvitations().subscribe(invitedChannels => this.channels = (invitedChannels));
  }

  doJoin(channel: Channel) {
    this.channelService.joinChannel(channel).subscribe(c => {
        if (c) {
          this.router.navigate(['channel', c.id]);
        }
      }
    );
  }

  doRemove(channel: Channel) {
    this.channelService.removeInvitation(channel.id).subscribe(success => {
      if (success) {
        console.log("sucessfully removed invitation");
      } else {
        console.log("failed to remove invitation");
      }

      this.loadInvitations();
    })
  }

  private loadInvitationSubscription() {
    this.channelService.getInvitationSubscription().subscribe(invitedChannels => {
      console.info("Invitation Subscription updated: " + invitedChannels.length);
      return this.channels = (invitedChannels);
    });
  }
}
