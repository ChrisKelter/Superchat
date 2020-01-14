import {Apollo} from 'apollo-angular';
import {Observable} from 'rxjs';
import {map} from 'rxjs/operators';
import {Tag} from './Tag';
import {AllOriginTags, AllTags, combineTags, CombineTags, createTag, CreateTag, getAllTags, getOriginTags} from './tag.queries';
import {Injectable} from '@angular/core';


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

  public getAllOrigin(): Observable<Tag[]> {
    return this.apollo.query<AllOriginTags>({
      query: getOriginTags
    }).pipe(
      map(result => result.data.allOriginTags)
    );
  }

  public addTag(tag: Tag) {
    return this.apollo.mutate<CreateTag>({
      mutation: createTag,
      variables: {tag}
    }).pipe(map(res => res.data.createTag));
  }

  public combineTags(origin: Tag, alias: Tag) {
    return this.apollo.mutate<CombineTags>({
      mutation: combineTags,
      variables: {origin, alias}
    }).pipe(map(res => res.data.combineTags));
  }
}
