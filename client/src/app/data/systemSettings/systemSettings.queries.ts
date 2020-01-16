import gql from 'graphql-tag';
import {SystemSettings} from './systemSettings';

export interface GetSystemSettings {
  getSystemSettings: SystemSettings;

}

export const getSystemSettings = gql`
  query getSystemSettings {
    getSystemSettings {
      id
      supportedFileTypes
      chosenFileTypes
      maxUploadSize
    }
  }
`;


export interface UpdateSystemSettings {
  updateSystemSettings: SystemSettings;
}

export const updateSystemSettings = gql`
  mutation updateSystemSettings($systemSettings:SystemSettingsInput){
    updateSystemSettings(input:$systemSettings){
      id
      supportedFileTypes
      maxUploadSize
    }
  }
`;
