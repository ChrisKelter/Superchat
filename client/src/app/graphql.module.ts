import {NgModule} from '@angular/core';
import {APOLLO_OPTIONS, ApolloModule} from 'apollo-angular';
import {HttpLink, HttpLinkModule} from 'apollo-angular-link-http';
import {InMemoryCache} from 'apollo-cache-inmemory';
import {HttpClientModule} from '@angular/common/http';
import { createUploadLink } from 'apollo-upload-client';
import {ApolloLink, concat} from 'apollo-link';
import {AuthService} from './authentication/auth.service';
import {GRAPHQL_ENDPOINT} from './app.config';
import {AuthStorageService} from './authentication/auth-storage.service';


/**
 * Entry point of GraphQL server
 */
const uri = GRAPHQL_ENDPOINT;

function isUpload(operation) {
  if (operation.variables) {
    for (const key in operation.variables) {
      if (operation.variables[key] instanceof FileList || operation.variables[key] instanceof File) {
        return true;
      }
    }
  }
  return false;
}

/**
 * Creates apollo client
 * @param httpLink for apollo client
 */
export function createApollo(httpLink: HttpLink) {
  const authMiddleware = new ApolloLink((req, next) => {
    if (AuthStorageService.isAuthenticated()) {
      req.setContext({
        headers: {
          Authorization: `Bearer ` + AuthStorageService.getAccessToken(),
        }
      });
    }
    return next(req);
  });

  const newLink = ApolloLink.split(
    operation => {
      return isUpload(operation);
    },
    concat(authMiddleware, createUploadLink({uri})),
    httpLink.create({uri})
  );

  return {
    link: newLink,
    cache: new InMemoryCache({ addTypename: false }),
    // globally disable cache (https://stackoverflow.com/questions/47879016/how-to-disable-cache-in-apollo-link-or-apollo-client)
    defaultOptions: {
      query: {
        fetchPolicy: 'network-only'
      }
    },
  };
}

/**
 * Creates the apollo client
 */
@NgModule({
  exports: [ApolloModule, HttpLinkModule, HttpClientModule],
  providers: [
    {
      provide: AuthService,
    },
    {
      provide: APOLLO_OPTIONS,
      useFactory: createApollo,
      deps: [HttpLink],
    }
  ],
})
export class GraphQLModule {
}
