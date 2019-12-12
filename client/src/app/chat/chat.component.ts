import {Component, OnChanges, OnInit, ViewChild} from '@angular/core';
import {MatTableDataSource} from '@angular/material/table';
import {MatPaginator} from '@angular/material/paginator';
import {MatSort, Sort} from '@angular/material/sort';
import {Channel, Message} from '../channel/Channel';
import {ChannelService} from '../channel/channel.service';
import {AuthService} from '../authentication/auth.service';

@Component({
  selector: 'app-chat-component',
  templateUrl: './chat.component.html',
  styleUrls: ['./chat.component.css']
})
export class ChatComponent implements OnInit, OnChanges {

  messageText: string;
  sortedData: Message[];
  selectedChannel: Channel;
  selectedMessage: Message;
  tableSource: MatTableDataSource<Message>;
  displayedMessageColumns = ['name','timestamp', 'creator']

  dataSource: MatTableDataSource<Channel>;
  displayedColumns = ['name'];

  @ViewChild(MatPaginator, {static: true}) paginator: MatPaginator;
  @ViewChild(MatSort, {static: true}) sort: MatSort;

  constructor(private channelService: ChannelService, private authService: AuthService) {
    this.dataSource = new MatTableDataSource();
    this.tableSource = new MatTableDataSource();
  }

  sortData(sort: Sort) {
    const data = this.tableSource.data;
    this.sortedData = data.sort((a, b) => {
      const isAsc = sort.direction === 'asc';
      switch (sort.active) {
        case 'timestamp':
          return compare(a.timestamp, b.timestamp, isAsc);
        default:
          return 0;
      }
    });
  }

  ngOnInit() {
    this.loadChannels();
  }

  ngOnChanges() {
    this.loadChannels();
  }

  private loadChannels() {
    this.channelService.getAll().subscribe(channels => {
      this.dataSource.data = channels;
      this.dataSource.paginator = this.paginator;
      this.dataSource.sort = this.sort;
      console.log(this.dataSource);
    });
  }

  filterChannels(value: string) {
    this.dataSource.filter = value.trim().toLowerCase();
    if (this.dataSource.paginator) {
      this.dataSource.paginator.firstPage();
    }
  }

  sendMessage() {
    let newMessage;
    newMessage = new Message()
    newMessage.text = this.messageText;

    this.channelService.sendMessage(newMessage, this.selectedChannel.id).subscribe(message => {
      this.tableSource.data.push(message);
      this.tableSource._updateChangeSubscription();
      this.loadMessagesFromSelectedChannel();
    });
  }

  onSelect(channel: Channel): void {
    this.selectedChannel = channel;
    this.loadMessagesFromSelectedChannel();
    this.subscription();
  }

  onMessageSelect(message: Message) {
    this.selectedMessage = message;
  }

  private loadMessagesFromSelectedChannel() {
    this.channelService.getAllMessagesFromChannel(this.selectedChannel.id).subscribe(messages => {
      this.tableSource.data = messages;
    });
  }

  private subscription() {
    this.channelService.getMessages(this.selectedChannel.id).subscribe(messages => {
      this.tableSource.data = messages;
    });
  }

}

function compare(a: number | string, b: number | string, isAsc: boolean) {
  return (a < b ? -1 : 1) * (isAsc ? 1 : -1);
}
