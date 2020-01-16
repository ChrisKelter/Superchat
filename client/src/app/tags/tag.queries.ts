import gql from 'graphql-tag';
import {Tag} from './Tag';
import {Channel} from "../channel/Channel";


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

export interface CreateTag {
  createTag: Tag;
}

export const createTag = gql`
    mutation createTag($tag:TagInput){
        createTag(input:$tag){
            name
        }
    }
`;

