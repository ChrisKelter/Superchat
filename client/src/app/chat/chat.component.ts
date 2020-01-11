import {Component, OnChanges, OnInit, ViewChild} from '@angular/core';
import {MatTableDataSource} from '@angular/material/table';
import {MatSort, Sort} from '@angular/material/sort';
import {Channel, Message} from '../channel/Channel';
import {ChannelService} from '../channel/channel.service';
import {AuthService} from '../authentication/auth.service';
import {Tag} from '../tags/Tag';
import {DEFAULT_PROFILE_IMG} from '../app.config';
import {User} from '../data/user/user';
import {UserService} from '../data/user/user.service';

@Component({
  selector: 'app-chat-component',
  templateUrl: './chat.component.html',
  styleUrls: ['./chat.component.css']
})
export class ChatComponent implements OnInit, OnChanges {

  messageText: string;
  tagname: string;
  chatData: Message[];
  tags: Tag[] = [];
  selectedChannel: Channel;
  selectedMessage: Message;
  tableSource: MatTableDataSource<Message>;
  avatar = DEFAULT_PROFILE_IMG;
  currentUser: User;

  dataSource: MatTableDataSource<Channel>;
  displayedColumns = ['name'];

  @ViewChild(MatSort, {static: true}) sort: MatSort;

  constructor(private channelService: ChannelService, private authService: AuthService, private userService: UserService) {
    this.dataSource = new MatTableDataSource();
    this.tableSource = new MatTableDataSource();
  }

  ngOnInit() {
    this.loadChannels();
    this.loadAllTags();
    this.loadUserData();
  }

  ngOnChanges() {
    this.loadChannels();
  }

  private loadChannels() {
    this.channelService.getAll().subscribe(channels => {
      this.dataSource.data = channels;
      this.dataSource.sort = this.sort;
      console.log(this.dataSource);
    });
  }

  filterChannels(value: string) {
    this.dataSource.filter = value.trim().toLowerCase();
  }

  sendMessage() {
    let newMessage;
    let newTag;
    newTag = new Tag();
    newMessage = new Message();
    newMessage.text = this.messageText;
    newTag.name = this.tagname;
    newMessage.tags = [];
    newMessage.tags[0] = newTag;

    this.channelService.sendMessage(newMessage, this.selectedChannel.id).subscribe(message => {
      this.chatData.push(message);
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
      this.chatData = messages;
    });
  }

  private subscription() {
    this.channelService.getMessages(this.selectedChannel.id).subscribe(messages => {
      this.chatData = messages;
    });
  }

  private loadAllTags() {
    this.channelService.getAllTags().subscribe(tags => {
      this.tags = tags;
    });
  }
  private loadUserData() {
    this.userService.getCurrentUser().subscribe(data => {
      this.currentUser = data;
    });
  }
  private isCurrentUser(user: User) {
    if (user.username === this.currentUser.username) {
      return true;
    } else {
      return false;
    }
}

}

function compare(a: number | string, b: number | string, isAsc: boolean) {
  return (a < b ? -1 : 1) * (isAsc ? 1 : -1);
}
