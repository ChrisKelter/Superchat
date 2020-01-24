import {NestedTreeControl} from '@angular/cdk/tree';
import {Component, Input} from '@angular/core';
import {MatTreeNestedDataSource} from '@angular/material/tree';
import {Channel} from "../channel/Channel";


/**
 * @title Tree with nested nodes
 */
@Component({
  selector: 'app-channel-tree',
  templateUrl: './channel-tree.component.html',
  styleUrls: ['./channel-tree.component.css']
})
export class ChannelTreeComponent {
  private _channelList:Channel[];
  @Input() set channelList(value: Channel[]){
    this._channelList = value;
    console.info(this.channelList);
    this.dataSource.data = value;
  };
  get channelList():Channel[]{
    return this._channelList
  }

  treeControl = new NestedTreeControl<Channel>(channel => channel.subChannels);
  dataSource = new MatTreeNestedDataSource<Channel>();

  hasChild = (_: number, channel: Channel) => !!channel.subChannels && channel.subChannels.length > 0;
}

