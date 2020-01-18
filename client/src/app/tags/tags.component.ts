import {Component, OnInit, ViewChild} from '@angular/core';
import {Tag} from '../tags/Tag';
import {TagService} from './tag.service';
import {MatPaginator, MatSort, MatTableDataSource} from '@angular/material';
import {Message} from "../channel/Channel";


@Component({
  selector: 'app-tags',
  templateUrl: './tags.component.html',
  styleUrls: ['./tags.component.css']
})

export class TagsComponent implements OnInit {

  dataSource: MatTableDataSource<Tag>;
  tagName: string;
  displayedColumns = ['name'];
  @ViewChild(MatPaginator, {static: true}) paginator: MatPaginator;
  @ViewChild(MatSort, {static: true}) sort: MatSort;

  constructor( private tagService: TagService) {
    this.dataSource = new MatTableDataSource();
  }

  ngOnInit() {
    this.loadTags();
  }

  public loadTags() {
    this.tagService.getAll().subscribe(tags => {
      this.dataSource.data = tags;
      this.dataSource.paginator = this.paginator;
      this.dataSource.sort = this.sort;
    });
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

}
