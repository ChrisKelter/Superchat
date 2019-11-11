import {NgModule} from '@angular/core';
import {APOLLO_OPTIONS, ApolloModule} from 'apollo-angular';
import {HttpLink, HttpLinkModule} from 'apollo-angular-link-http';
import {InMemoryCache} from 'apollo-cache-inmemory';
import {HttpClientModule} from '@angular/common/http';

/**
 * Entry point of GraphQL server
 */
const uri = 'http://localhost:8080/graphql';


/**
 * Creates apollo client
 * @param httpLink for apollo client
 */
export function createApollo(httpLink: HttpLink) {
  return {
    link: httpLink.create({uri}),
    cache: new InMemoryCache(),
    // globally disable cache (https://stackoverflow.com/questions/47879016/how-to-disable-cache-in-apollo-link-or-apollo-client)
    defaultOptions: {
      query: {
        fetchPolicy: 'network-only'
      }
    }
  };
}

/**
 * Creates the apollo client
 */
@NgModule({
  exports: [ApolloModule, HttpLinkModule, HttpClientModule],
  providers: [
    {
      provide: APOLLO_OPTIONS,
      useFactory: createApollo,
      deps: [HttpLink],
    },
  ],
})
export class GraphQLModule {
}
