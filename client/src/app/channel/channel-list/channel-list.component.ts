import {Component, OnInit, ViewChild} from '@angular/core';
import {MatDialog, MatDialogConfig} from '@angular/material/dialog';
import {MatPaginator} from '@angular/material/paginator';
import {MatSort} from '@angular/material/sort';
import {Channel} from '../Channel';
import {ChannelService} from '../channel.service';
import {AuthService} from '../../authentication/auth.service';
import {ManageChannelDialogComponent} from '../manage-channel-dialog/manage-channel-dialog.component';
import {ConfirmDialogComponent} from '../../confirm-dialog/confirm-dialog.component';
import {Router} from '@angular/router';


@Component({
    selector: 'app-channel-list',
    templateUrl: './channel-list.component.html',
    styleUrls: ['./channel-list.component.css']
})
export class ChannelListComponent implements OnInit {
    channelList: Channel[];

    search: String = "";

    @ViewChild(MatPaginator, {static: true}) paginator: MatPaginator;
    @ViewChild(MatSort, {static: true}) sort: MatSort;
    private dialogConfig = new MatDialogConfig();


    constructor(private channelService: ChannelService, private authService: AuthService, private dialog: MatDialog, private router: Router) {
        this.dialogConfig.width = '500px';
        this.dialogConfig.maxHeight = '80vh';
    }

    ngOnInit() {
        this.loadChannels();
        this.subscribeToChannelupdates();
    }

    private loadChannels() {
        this.channelService.getAll().subscribe(refreshedChannels => {
            this.channelList = refreshedChannels
        });
    }

    private subscribeToChannelupdates() {
        this.channelService.getChannelSubscription().subscribe(() => {
            this.channelService.getAll().subscribe(refreshedChannels => {
                this.channelList = refreshedChannels
            });
        })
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
                this.loadChannels();
            }
        });
    }


    doDelete = (channel: Channel) => {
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
                this.channelService.delete(channel.id).subscribe(deleted => {
                    if (deleted) {
                        console.log('Deleted successfully');
                    } else {
                        console.log('Could not delete');
                    }
                });
            }
        });
    };

    openEdit = (channel: Channel) => {
        this.dialogConfig.data = {
            channel,
            newUser: false
        };

        const dialogRef = this.dialog.open(ManageChannelDialogComponent, this.dialogConfig);
        dialogRef.afterClosed().subscribe(saveResult => {
            if (saveResult && saveResult.success) {
                this.loadChannels();
            }
        });
    };

    navigateToChannel = (channel: Channel): void => {
        this.router.navigate(['channel', channel.id]);
    };
}
