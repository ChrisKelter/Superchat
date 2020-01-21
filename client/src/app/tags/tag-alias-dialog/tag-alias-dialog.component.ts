import {Component, Inject, OnInit} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialogRef, MatTableDataSource} from '@angular/material';
import {Tag} from '../Tag';
import {TagService} from '../tag.service';
import {MatDialogConfig} from '@angular/material/dialog';

@Component({
  selector: 'app-tag-alias-dialog',
  templateUrl: './tag-alias-dialog.component.html',
  styleUrls: ['./tag-alias-dialog.component.css']
})
export class TagAliasDialogComponent implements OnInit {

  dataSource: MatTableDataSource<Tag>;
  displayedColumns = ['name'];
  dialogConfig = new MatDialogConfig();
  tags: Tag[];
  tag: Tag;

  constructor(
    private tagService: TagService,
    @Inject(MAT_DIALOG_DATA) public data
  ) {
    this.dataSource = new MatTableDataSource();
    this.dialogConfig.width = '150px';
    this.dialogConfig.maxHeight = '80vh';
    this.tag = Object.assign(new Tag(), this.data.tag);
  }

  ngOnInit() {
    this.loadAliases();
  }

  public loadAliases() {
    this.tagService.getAllAliasesForTag(this.tag).subscribe(tags => {
      this.tags = tags;
      this.dataSource.data = tags;
    });
  }
}
