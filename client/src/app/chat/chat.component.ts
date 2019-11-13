import {Component, OnInit, ViewChild} from '@angular/core';
import {MatTableDataSource} from '@angular/material/table';
import {MatSnackBar} from '@angular/material/snack-bar';
import {MatDialog, MatDialogConfig} from '@angular/material/dialog';
import {MatPaginator} from '@angular/material/paginator';
import {MatSort} from '@angular/material/sort';
import {MessageService} from '../data/message/message.service';
import {Message} from '../data/message/message';
import {User} from '../data/user/user';


@Component({
  selector: 'app-chat',
  templateUrl: './chat.component.html',
  styleUrls: ['./chat.component.css']
})
export class ChatComponent implements OnInit {
  snackBackConfig = {
    duration: 5000
  };
  dialogConfig = new MatDialogConfig();
  dataSource: MatTableDataSource<Message>;
  displayedColumns: string[] = ['id', 'text', 'timestamp', 'creator'];
  @ViewChild(MatPaginator, {static: true}) paginator: MatPaginator;
  @ViewChild(MatSort, {static: true}) sort: MatSort;

  constructor(
    private messageService: MessageService,
    private dialog: MatDialog,
    private snackBar: MatSnackBar
  ) {
    this.dataSource = new MatTableDataSource();
    this.dialogConfig.width = '500px';
    this.dialogConfig.maxHeight = '80vh';
  }

  ngOnInit() {
    this.loadMessages();
  }

  public loadMessages() {
    this.messageService.getAllMessages().subscribe(messages => {
      this.dataSource.data = messages;
      this.dataSource.paginator = this.paginator;
      this.dataSource.sort = this.sort;
    });
  }

  public filterMessage(value: string) {
    this.dataSource.filter = value.trim().toLowerCase();

    if (this.dataSource.paginator) {
      this.dataSource.paginator.firstPage();
    }
  }
}
