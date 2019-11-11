import {Component, OnChanges, OnInit, ViewChild} from '@angular/core';
import {MatTableDataSource} from '@angular/material/table';
import {MatDialog, MatDialogConfig} from '@angular/material/dialog';
import {MatPaginator} from '@angular/material/paginator';
import {MatSort} from '@angular/material/sort';
import {Channel} from '../Channel';
import {ChannelService} from '../channel.service';
import {AuthService} from '../../authentication/auth.service';
import {ManageChannelDialogComponent} from '../manage-channel-dialog/manage-channel-dialog.component';
import {ConfirmDialogComponent} from '../../confirm-dialog/confirm-dialog.component';
import {UserRole} from '../../data/user/user';
import {ManageUserDialogComponent} from '../../manage-user/manage-user-dialog/manage-user-dialog.component';


@Component({
  selector: 'app-channel-list',
  templateUrl: './channel-list.component.html',
  styleUrls: ['./channel-list.component.css']
})
export class ChannelListComponent implements OnInit {

  dataSource: MatTableDataSource<Channel>;
  displayedColumns = ['name', 'creator'];
  @ViewChild(MatPaginator, {static: true}) paginator: MatPaginator;
  @ViewChild(MatSort, {static: true}) sort: MatSort;
  private dialogConfig = new MatDialogConfig();


  constructor(private channelService: ChannelService, private authService: AuthService, private dialog: MatDialog) {
    this.dataSource = new MatTableDataSource();
    this.dialogConfig.width = '500px';
    this.dialogConfig.maxHeight = '80vh';
  }

  ngOnInit() {
    this.loadChannels();
    if (this.authService.hasAuthority([UserRole[UserRole.CHANNEL_EDITOR]])) {
      this.displayedColumns.push('action');
    }
  }


  private loadChannels() {
    this.channelService.getAll().subscribe(channels => {
      this.dataSource.data = channels;
      this.dataSource.paginator = this.paginator;
      this.dataSource.sort = this.sort;
    });
  }

  openAddChannel() {
    const newChannel = new Channel();
    this.dialogConfig.data = {
      channel: newChannel,
      isNew: true
    };
    const dialogRef = this.dialog.open(ManageChannelDialogComponent, this.dialogConfig);
    dialogRef.afterClosed().subscribe(saveResult => {
      if (saveResult && saveResult.success) {
        this.dataSource.data.push(saveResult.channel);
        this.dataSource._updateChangeSubscription();
        // actually only above or below needed
        this.loadChannels();
      }
    });
  }

  filterChannels(value: string) {
    this.dataSource.filter = value.trim().toLowerCase();
    if (this.dataSource.paginator) {
      this.dataSource.paginator.firstPage();
    }
  }

  doDelete(channel: Channel) {

    const dialogConfig = new MatDialogConfig();
    dialogConfig.width = '500px';
    dialogConfig.maxHeight = '600px';
    dialogConfig.data = {
      title: 'Delete',
      message: 'Do you want to delete the Channel  \'' + channel.name + '\'?',
      confirm: 'YES',
      cancel: 'NO'
    };

    const dialogRef = this.dialog.open(ConfirmDialogComponent, dialogConfig);
    dialogRef.afterClosed().subscribe(confirmed => {
      if (confirmed) {
        this.channelService.delete(channel.name).subscribe(deleted => {
          if (deleted) {
            this.loadChannels();
            console.log('Deleted successfully');
          } else {
            console.log('Couldnt delete');
          }
        });
      }
    });


  }

  openEdit(channel: Channel) {
    this.dialogConfig.data = {
      channel,
      newUser: false
    };

    const dialogRef = this.dialog.open(ManageChannelDialogComponent, this.dialogConfig);
    dialogRef.afterClosed().subscribe(saveResult => {
      if (saveResult && saveResult.success) {
        this.loadChannels();
      } else if (saveResult) {
        console.error('failed to edit channel');
      }
    });
  }
}
