import {Apollo} from 'apollo-angular';
import {Observable} from 'rxjs';
import {map} from 'rxjs/operators';
import {Tag} from './Tag';
import {AllTags, getAllTags} from './tag.queries';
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


}
