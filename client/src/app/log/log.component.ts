import { Component, OnInit, ViewChild } from '@angular/core';
import { MatTableDataSource } from '@angular/material/table';
import { Log } from '../data/log/log';
import { LogService } from '../data/log/log.service';
import { MatDialog, MatDialogConfig } from '@angular/material/dialog';
import { MatPaginator } from '@angular/material/paginator';
import { MatSort } from '@angular/material/sort';

/**
 * Component to display the log for administrators.
 * @author Lukas Dötlinger
 */
@Component({
  selector: 'app-log',
  templateUrl: './log.component.html',
  styleUrls: ['./log.component.css']
})
export class LogComponent implements OnInit {
  dialogConfig = new MatDialogConfig();
  dataSource: MatTableDataSource<Log>;
  displayedColumns: string[] = ['event', 'timestamp', 'message'];
  @ViewChild(MatPaginator, {static: true}) paginator: MatPaginator;
  @ViewChild(MatSort, {static: true}) sort: MatSort;
  allLogs: Log[];

  constructor(
    private logService: LogService
  ) {
    this.dataSource = new MatTableDataSource();
  }

  ngOnInit() {
    this.loadLogs();
  }

  public loadLogs() {
    this.logService.getAllLogs().subscribe(logs => {
      this.allLogs = logs;
      this.dataSource.data = logs;
      this.dataSource.paginator = this.paginator;
      this.dataSource.sort = this.sort;
    });
  }
}
