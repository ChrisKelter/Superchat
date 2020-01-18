import {Apollo} from 'apollo-angular';
import {Observable} from 'rxjs';
import {map} from 'rxjs/operators';
import {Tag} from './Tag';
import {AllTags, createTag, CreateTag, getAllTags} from './tag.queries';
import {Injectable} from '@angular/core';
import {Message} from "../channel/Channel";


@Injectable({
  providedIn: 'root'
})
export class TagService {

  constructor(private apollo: Apollo) {}

  public getAll(): Observable<Tag[]> {
    return this.apollo.query<AllTags>({
      query: getAllTags
    }).pipe(
      map(result => result.data.allTags)
    );
  }
  public addTag(tag: Tag) {
    return this.apollo.mutate<CreateTag>({
      mutation: createTag,
      variables: {tag}
    }).pipe(map(res => res.data.createTag));
  }
}
