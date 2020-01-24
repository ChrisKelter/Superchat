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
      isAlias
    }
  }
`;

export interface AllOriginTags {
  allOriginTags: Tag[];
}

export const getOriginTags = gql`
  query allOriginTags{
    allOriginTags{
      id
      name
      isAlias
    }
  }
`;

export interface AllAliasesForTag {
  allAliasesForTag: Tag[];
}

export const getAllAliasesForTag = gql`
  query allAliasesForTag($tag:TagInput){
    allAliasesForTag(tag:$tag){
      id
      name
      isAlias
    }
  }
`;

export interface CreateTag {
  createTag: Tag;
}

export const createTag = gql`
    mutation createTag($tag:TagInput){
        createTag(input:$tag){
          id
          name
          isAlias
        }
    }
`;

export interface UpdateTag {
  updateTag: boolean;
}

export const updateTag = gql`
    mutation updateTag($tag:TagInput){
      updateTag(input:$tag){
        id
        name
        isAlias
      }
    }
`;

