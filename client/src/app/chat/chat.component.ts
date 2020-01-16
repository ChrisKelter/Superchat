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
import {MatDialog, MatDialogConfig} from '@angular/material/dialog';
import {ManageMessageDialogComponent} from './manage-message-dialog/manage-message-dialog.component';
import {MessageTagDialogComponent} from './message-tag-dialog/message-tag-dialog.component';
import {MessageAttachmentDialogComponent} from './message-attachment-dialog/message-attachment-dialog.component';
import {Validators} from '@angular/forms';
import {SystemSettings} from "../data/systemSettings/systemSettings";
import {SystemSettingService} from "../data/systemSettings/systemSetting.service";



@Component({
  selector: 'app-chat-component',
  templateUrl: './chat.component.html',
  styleUrls: ['./chat.component.css']
})
export class ChatComponent implements OnInit, OnChanges {

  messageText: string;

  chatData: Message[];
  tags: Tag[] = [];
  selectedChannel: Channel;
  avatar = DEFAULT_PROFILE_IMG;
  currentUser: User;
  private dialogConfig = new MatDialogConfig();

  selectedTags: Tag[] = [];
  attachment: File = null;

  systemSettings: SystemSettings;

  dataSource: MatTableDataSource<Channel>;
  displayedColumns = ['name'];

  @ViewChild(MatSort, {static: true}) sort: MatSort;

  constructor(private channelService: ChannelService,
              private authService: AuthService,
              private userService: UserService,
              private systemSettingService: SystemSettingService,
              private dialog: MatDialog) {
    this.dataSource = new MatTableDataSource();
    this.dialogConfig.width = '500px';
    this.dialogConfig.maxHeight = '80vh';
    this.dialogConfig.minHeight = '200px';
    this.dialogConfig.minWidth = '500px';
  }

  ngOnInit() {
    this.loadChannels();
    this.loadAllTags();
    this.loadUserData();
    this.loadSystemSettings();
    this.messageText = '';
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
    newMessage = new Message();
    newMessage.text = this.messageText;
    newMessage.tags = this.selectedTags;
    if ((this.messageText != '') || (this.attachment != null)) {

      this.channelService.sendMessage(newMessage, this.selectedChannel.id, this.attachment).subscribe(message => {
        this.loadMessagesFromSelectedChannel();
      });

      this.selectedTags = [];
      this.messageText = '';
      this.attachment = null;
    }

  }

  onSelect(channel: Channel): void {
    this.selectedChannel = channel;
    this.loadMessagesFromSelectedChannel();
    this.subscription();
  }

  private loadMessagesFromSelectedChannel() {
    this.channelService.getAllMessagesFromChannel(this.selectedChannel.id).subscribe(messages => {
      this.chatData = messages.sort((n1, n2) => {
        if ((n1.id - n2.id) > 0) {
          console.log(n1.id + '>' + n2.id);
          return 1;
        }

        if ((n1.id - n2.id) < 0) {
          console.log(n1.id + '<' + n2.id);
          return -1;
        }

        return 0;
      });
    });
  }

  private subscription() {
    this.channelService.getMessages(this.selectedChannel.id).subscribe(messages => {
      this.chatData = messages.sort((n1, n2) => {
        if ((n1.id - n2.id) > 0) {
          console.log(n1.id + '>' + n2.id);
          return 1;
        }

        if ((n1.id - n2.id) < 0) {
          console.log(n1.id + '<' + n2.id);
          return -1;
        }

        return 0;
      });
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

  private isCreator(message: Message) {
    if (message.creator.username === this.currentUser.username) {
      return true;
    } else {
      return false;
    }
  }

  public openMessageDialog(message: Message) {
    this.dialogConfig.data = {
      message,
      channel: this.selectedChannel,
    };
    const dialogRef = this.dialog.open(ManageMessageDialogComponent, this.dialogConfig);
    dialogRef.afterClosed().subscribe(saveResult => {
      if (saveResult && saveResult.success) {
        console.log('Message editing success');
        this.loadMessagesFromSelectedChannel();
      }
    });

  }

  openTagDialog() {
    const dialogConfig = new MatDialogConfig();

    dialogConfig.disableClose = false;
    dialogConfig.autoFocus = true;
    dialogConfig.width = '500px';
    dialogConfig.maxHeight = '80vh';


    dialogConfig.data = {
      tags: this.selectedTags,
    };

    const dialog = this.dialog.open(MessageTagDialogComponent, dialogConfig);
    dialog.afterClosed().subscribe(saveResult => {
      if (saveResult != null) {
        this.selectedTags = saveResult;
      }
    });

  }

  openAttachmentDialog() {
    const dialogConfig = new MatDialogConfig();

    dialogConfig.disableClose = false;
    dialogConfig.autoFocus = true;
    dialogConfig.width = '500px';
    dialogConfig.maxHeight = '80vh';


    dialogConfig.data = {
      attachment: this.attachment,
      maxFileSize: this.systemSettings.maxUploadSize,
      attachType: this.systemSettings.chosenFileTypes,
    };

    const dialog = this.dialog.open(MessageAttachmentDialogComponent, dialogConfig);
    dialog.afterClosed().subscribe(saveResult => {
      if (saveResult != null) {
        this.attachment = saveResult;
      }
    });

  }

  public parseDate(date: string) {
    const dict = {
      Jan: '01',
      Feb: '02',
      Mar: '03',
      Apr: '04',
      May: '05',
      Jun: '06',
      Jul: '07',
      Aug: '08',
      Sep: '09',
      Oct: '10',
      Nov: '11',
      Dec: '12',
    };
    console.log(date);
    const splitted = date.split(' ', 6);
    const rebuilt = splitted[5] + '-' + dict[splitted[1]] + '-' + splitted[2] + 'T' + splitted[3];
    return new Date(rebuilt);
  }

  private hasAvatar(message: Message) {
    if (message.creator.avatar) {
      return true;
    } else {
      return false;
    }
  }

  private hasTags(message: Message) {
    if (message.tags.length > 0) {
      return true;
    } else {
      return false;
    }
  }

  private hasAttachment() {
    if (this.attachment != null) {
      return true;
    } else {
      return false;
    }
  }

  private messageWithAttachment(message: Message) {
    if (message.attachment != null) {
      return true;
    } else {
      return false;
    }
  }

  loadSystemSettings(){
    this.systemSettingService.getSystemSettings().subscribe(sysSet => {
      this.systemSettings = sysSet;
      console.log(this.systemSettings);
    });
  }

}

