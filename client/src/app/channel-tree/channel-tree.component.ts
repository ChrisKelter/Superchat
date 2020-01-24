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

  @Input() navigateToChannel;
  @Input() openEdit;
  @Input() doDelete;

  @Input() set channelList(value: Channel[]){
    console.info("before:");
    console.info(value);
    this._channelList = this.buildTree(Object.assign([], value));
    console.info("after: ");
    console.info(this._channelList);
    this.dataSource.data = this._channelList;
  };
  get channelList():Channel[]{
    return this._channelList
  }

  constructor() {
    console.log(this.navigateToChannel)
  }

  treeControl = new NestedTreeControl<Channel>(channel => channel.subChannels);
  dataSource = new MatTreeNestedDataSource<Channel>();

  hasChild = (_: number, channel: Channel) => !!channel.subChannels && channel.subChannels.length > 0;

  /**
   * builds a tree out of the flat channels list
   *
   * @param list
   */
  private buildTree(list: Channel[]) {
    list.forEach(channel => {
      channel.subChannels = channel.subChannels.map(subChannel => {
        let index = list.findIndex(c=> c.id==subChannel.id);
        return list.splice(index, 1)[0];
      })
    });
    return list;
  }
}

