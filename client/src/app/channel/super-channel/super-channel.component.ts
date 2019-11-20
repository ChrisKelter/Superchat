import {Component, OnInit} from '@angular/core';
import {ActivatedRoute, ParamMap} from '@angular/router';
import {ChannelService} from '../channel.service';
import {Channel} from '../Channel';

@Component({
  selector: 'app-super-channel',
  templateUrl: './super-channel.component.html',
  styleUrls: ['./super-channel.component.css']
})
export class SuperChannelComponent implements OnInit {
  private channel: Channel;
  private loading = true;

  constructor(private route: ActivatedRoute, private channelService: ChannelService) {
  }

  ngOnInit() {
    this.route.paramMap.subscribe(
      ((params: ParamMap) => {
        const id: number = +params.get('id');
        this.channelService.getById(id).subscribe(channel => {
            this.channel = channel;
            this.loading = false;
          }
        );
      }));
  }

}
