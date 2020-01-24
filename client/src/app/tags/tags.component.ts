import {Component, OnInit, ViewChild} from '@angular/core';
import {Tag} from '../tags/Tag';
import {TagService} from './tag.service';
import {MatPaginator, MatSnackBar, MatSort, MatTableDataSource} from '@angular/material';
import {MatDialog, MatDialogConfig} from '@angular/material/dialog';
import {ManageTagDialogComponent} from './manage-tag-dialog/manage-tag-dialog.component';
import {TagAliasDialogComponent} from './tag-alias-dialog/tag-alias-dialog.component';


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
  name: string;
  dialogConfig = new MatDialogConfig();
  displayedColumns = ['name', 'action'];
  @ViewChild(MatPaginator, {static: true}) paginator: MatPaginator;
  @ViewChild(MatSort, {static: true}) sort: MatSort;
  allTags: Tag[];
  originTags: Tag[];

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
    });
    this.tagService.getAllOrigin().subscribe(tags => {
      this.originTags = tags;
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

  public openAddTag() {
    const newTag = new Tag();
    this.dialogConfig.data = {
      tag: newTag,
      newTag: true,
      allTags: this.allTags,
      originTags: this.originTags
    };

    const dialogRef = this.dialog.open(ManageTagDialogComponent, this.dialogConfig);
    dialogRef.afterClosed().subscribe(saveResult => {
      if (saveResult && saveResult.success) {
        this.dataSource.data.push(saveResult.tag);
        this.dataSource._updateChangeSubscription();
        this.snackBar.open('Added new tag successfully', '', this.snackBackConfig);
      } else if (saveResult) {
        this.snackBar.open('Failed to add tag', '', this.snackBackConfig);
      }
    });
  }

  public openEditTag(editTag: Tag) {
    this.dialogConfig.data = {
      tag: editTag,
      newTag: false,
      allTags: this.allTags,
      originTags: this.originTags
    };

    const dialogRef = this.dialog.open(ManageTagDialogComponent, this.dialogConfig);
    dialogRef.afterClosed().subscribe(saveResult => {
      if (saveResult && saveResult.success) {
        this.replaceTag(saveResult.tag)
        this.snackBar.open('Edited tag successfully', '', this.snackBackConfig);
      } else if (saveResult) {
        this.snackBar.open('Failed to edit tag', '', this.snackBackConfig);
      }
    });
  }

  private replaceTag(tag: Tag) {
    if (tag) {
      const index = this.dataSource.data.findIndex(p => p.id === tag.id);
      if (tag.isAlias) {
        this.dataSource.data.splice(index, 1);
      } else {
        this.dataSource.data[index] = tag;
      }
    }
    this.dataSource._updateChangeSubscription();
  }

  public showAliases(chosen: Tag) {
    this.dialogConfig.data = {
      tag: chosen,
    };

    const dialogRef = this.dialog.open(TagAliasDialogComponent, this.dialogConfig);
  }
}
