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
            name
        }
    }
`;

export interface CombineTags {
  combineTags: boolean;
}

export const combineTags = gql`
    mutation combineTags($origin:TagInput, $alias:TagInput){
      combineTags(input:$origin, input:$alias)
    }
`;

