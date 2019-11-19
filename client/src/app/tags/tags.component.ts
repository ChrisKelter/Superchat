import {Component, OnInit} from '@angular/core';
import {Tag} from '../tags/Tag';
import {TAGS} from './mock-tags';

@Component({
  selector: 'app-tags',
  templateUrl: './tags.component.html',
  styleUrls: ['./tags.component.css']
})

export class TagsComponent implements OnInit {
  tags = TAGS;
  selectedTag: Tag;

  constructor() { }

  ngOnInit() {
  }
}
