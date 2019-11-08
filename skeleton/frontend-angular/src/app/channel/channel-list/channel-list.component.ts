import {Component, OnChanges, OnInit, ViewChild} from '@angular/core';
import {MatTableDataSource} from '@angular/material/table';
import {MatDialog, MatDialogConfig} from '@angular/material/dialog';
import {MatPaginator} from '@angular/material/paginator';
import {MatSort} from '@angular/material/sort';
import {Channel} from '../Channel';
import {ChannelService} from '../channel.service';
import {AuthService} from '../../authentication/auth.service';
import {ManageChannelDialogComponent} from '../manage-channel-dialog/manage-channel-dialog.component';


@Component({
  selector: 'app-channel-list',
  templateUrl: './channel-list.component.html',
  styleUrls: ['./channel-list.component.css']
})
export class ChannelListComponent implements OnInit, OnChanges {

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

  openAddChannel() {
    const newChannel = new Channel();
    this.dialogConfig.data = {
      channel: newChannel,
      isNew: true
    };
    const dialogRef = this.dialog.open(ManageChannelDialogComponent, this.dialogConfig);
    dialogRef.afterClosed().subscribe(saveResult => {
      if (saveResult.success) {
        this.dataSource.data.push(saveResult.channel);
        this.dataSource._updateChangeSubscription();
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
    // TODO
  }
}
