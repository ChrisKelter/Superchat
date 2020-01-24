import {NestedTreeControl} from '@angular/cdk/tree';
import {Component, Input} from '@angular/core';
import {MatTreeNestedDataSource} from '@angular/material/tree';
import {Channel} from "../Channel";
import {flatten} from "@angular/compiler";


/**
 * @title Tree with nested nodes
 */
@Component({
  selector: 'app-channel-tree',
  templateUrl: './channel-tree.component.html',
  styleUrls: ['./channel-tree.component.css']
})
export class ChannelTreeComponent {
  private _channelList: Channel[]=[];

  @Input() navigateToChannel;
  @Input() openEdit;
  @Input() doDelete;

  @Input() set search(value: string) {
    value = value.trim();
    if(value.length==0){
      this.dataSource.data = this._channelList;
    }else {
      this.dataSource.data = this._channelList.filter(channel => this.containsChannelName(channel,value));
      this.findChannelsToExpand(this.dataSource.data,value).forEach(c=>this.treeControl.expand(c))
    }
  }

  private findChannelsToExpand(list:Channel[],search:string):Channel[] {
    return flatten(list.map(c=>c.subChannels)).filter(channel=>this.containsChannelName(channel,search))
  }

  private containsChannelName(channel:Channel, search: string){
    return channel.name.includes(search) || channel.subChannels.some(sub => this.containsChannelName(sub, search));
  }


  @Input() set channelList(value: Channel[]) {
    console.info("before:");
    console.info(value);
    this._channelList = this.buildTree(Object.assign([], value));
    console.info("after: ");
    console.info(this._channelList);
    this.dataSource.data = this._channelList;
  };


  constructor() {
    console.log(this.navigateToChannel)
  }

  treeControl = new NestedTreeControl<Channel>(channel => channel.subChannels);
  dataSource = new MatTreeNestedDataSource<Channel>();

  hasChild = (_: number, channel: Channel) => !!channel.subChannels && channel.subChannels.length > 0;

  /**
   * builds a recursive tree out of a flat channel list
   *
   * @param list
   */
  private buildTree(list: Channel[]) {
    if (list.length == 0) {
      return [];
    }
    let superChannels: Channel[] = [];
    let subChannels: Channel[] = [];

    list.forEach(channel => {
      let isSubChannel = list.some(c => c.subChannels.some(sc => sc.id == channel.id));
      if (isSubChannel) {
        subChannels.push(channel)
      } else {
        superChannels.push(channel)
      }
    });

    subChannels = this.buildTree(subChannels);

    superChannels.forEach(superChannel => {
      superChannel.subChannels = superChannel.subChannels.map(subChannel => subChannels.find(c => subChannel.id == c.id))
    });
    return superChannels;
  }
}

