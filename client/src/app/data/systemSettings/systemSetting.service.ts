import {Injectable} from "@angular/core";
import {Apollo} from "apollo-angular";
import {map} from "rxjs/operators";
import {SystemSettings} from "./systemSettings";
import {
  getSystemSettings,
  GetSystemSettings,
  updateSystemSettings,
  UpdateSystemSettings
} from "./systemSettings.queries";


@Injectable({
  providedIn: 'root'
})
export class SystemSettingService {

  constructor(private apollo: Apollo) {}

  public getSystemSettings(){
    return this.apollo.query<GetSystemSettings>({
      query: getSystemSettings
    }).pipe(map(res => res.data.getSystemSettings));
  }

  public updateSystemSettings(systemSettings: SystemSettings){
    return this.apollo.mutate<UpdateSystemSettings>({
      mutation: updateSystemSettings,
      variables: {systemSettings}
    }).pipe(map(res => res.data.updateSystemSettings));
  }

}
