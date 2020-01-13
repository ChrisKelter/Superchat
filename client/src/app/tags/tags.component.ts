import {Component, OnInit, ViewChild} from '@angular/core';
import {Tag} from '../tags/Tag';
import {TagService} from './tag.service';
import {MatPaginator, MatSnackBar, MatSort, MatTableDataSource} from '@angular/material';
import {Message} from "../channel/Channel";
import {ManageUserDialogComponent} from '../manage-user/manage-user-dialog/manage-user-dialog.component';
import {MatDialog, MatDialogConfig} from '@angular/material/dialog';
import {ManageTagDialogComponent} from './manage-tag-dialog/manage-tag-dialog.component';


@Component({
  selector: 'app-tags',
  templateUrl: './tags.component.html',
  styleUrls: ['./tags.component.css']
})

export class TagsComponent implements OnInit {
  snackBackConfig = {
    duration: 5000
  };
  dataSource: MatTableDataSource<Tag>;
  tagName: string;
  dialogConfig = new MatDialogConfig();
  displayedColumns = ['name'];
  @ViewChild(MatPaginator, {static: true}) paginator: MatPaginator;
  @ViewChild(MatSort, {static: true}) sort: MatSort;
  allTags: Tag[];

  constructor(
    private tagService: TagService,
    private dialog: MatDialog,
    private snackBar: MatSnackBar,
  ) {
    this.dataSource = new MatTableDataSource();
    this.dialogConfig.width = '500px';
    this.dialogConfig.maxHeight = '80vh';
  }

  ngOnInit() {
    this.loadTags();
  }

  public loadTags() {
    this.tagService.getAll().subscribe(tags => {
      this.allTags = tags;
      this.dataSource.data = tags;
      this.dataSource.paginator = this.paginator;
      this.dataSource.sort = this.sort;
    });
  }

  public filterTags(value: string) {
    this.dataSource.filter = value.trim().toLowerCase();

    if (this.dataSource.paginator) {
      this.dataSource.paginator.firstPage();
    }
  }

  addTag() {
    let newTag;
    newTag = new Tag()
    newTag.name = this.tagName;

    this.tagService.addTag(newTag).subscribe(tag => {
      this.dataSource._updateChangeSubscription();
      this.loadTags();
    });
  }

  public openAddTag() {
    const newTag = new Tag();
    this.dialogConfig.data = {
      tag: newTag,
      newTag: true,
      allUTags: this.allTags
    };

    const dialogRef = this.dialog.open(ManageTagDialogComponent, this.dialogConfig);
    dialogRef.afterClosed().subscribe(saveResult => {
      if (saveResult && saveResult.success) {
        this.dataSource.data.push(saveResult.tag);
        this.dataSource._updateChangeSubscription();
        this.snackBar.open('Added new user successfully', '', this.snackBackConfig);
      } else if(saveResult) {
        this.snackBar.open('Failed to add user', '', this.snackBackConfig);
      }
    });
  }
}
