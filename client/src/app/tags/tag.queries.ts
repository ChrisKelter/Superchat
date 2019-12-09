import gql from 'graphql-tag';
import {Tag} from './Tag';


export interface AllTags {
  allTags: Tag[];
}

export const getAllTags = gql`
  query allTags{
    allTags{
      id
      name
    }
  }
`;

