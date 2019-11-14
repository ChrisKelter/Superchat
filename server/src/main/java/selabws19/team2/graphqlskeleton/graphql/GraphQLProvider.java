package selabws19.team2.graphqlskeleton.graphql;

import com.google.common.base.Charsets;
import com.google.common.io.Resources;
import graphql.GraphQL;
import graphql.schema.GraphQLSchema;
import graphql.schema.idl.RuntimeWiring;
import graphql.schema.idl.SchemaGenerator;
import graphql.schema.idl.SchemaParser;
import graphql.schema.idl.TypeDefinitionRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.data.channel.ChannelDataFetcher;
import selabws19.team2.graphqlskeleton.graphql.datafetchers.AuthenticationFetcher;
import selabws19.team2.graphqlskeleton.graphql.datafetchers.UserDataFetcher;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.net.URL;

import static graphql.schema.idl.TypeRuntimeWiring.newTypeWiring;

/**
 * GraphQLProvider is the entry point of the GraphQL Server
 * Creates an GraphQL instance, reads the schema file and
 * registers data fetchers for requests
 * Source: https://www.graphql-java.com/tutorials/getting-started-with-spring-boot/
 * @author Christopher Kelter
 */
@Component
public class GraphQLProvider {
    private GraphQL graphQL;

    @Autowired
    private AuthenticationFetcher authenticationFetcher;

    @Autowired
    private UserDataFetcher userDataFetcher;

    @Autowired
    private ChannelDataFetcher channelDataFetcher;

    @Bean
    public GraphQL graphQL() {
        return graphQL;
    }

    /**
     * Reads the GraphQL schema file and creates the GraphQL instance
     * The schema will be available via HTTP on the default url /graphql
     * @throws IOException problems reading GraphQL schema file
     */
    @PostConstruct
    public void init() throws IOException {
        URL url = Resources.getResource("schema.graphqls");
        String sdl = Resources.toString(url, Charsets.UTF_8);
        GraphQLSchema graphQLSchema = buildSchema(sdl);
        this.graphQL = GraphQL.newGraphQL(graphQLSchema).build();
    }

    private GraphQLSchema buildSchema(String sdl) {
        TypeDefinitionRegistry typeRegistry = new SchemaParser().parse(sdl);
        RuntimeWiring runtimeWiring = buildWiring();
        SchemaGenerator schemaGenerator = new SchemaGenerator();
        return schemaGenerator.makeExecutableSchema(typeRegistry, runtimeWiring);
    }

    /**
     * buildWiring registers data fetchers to specific graphql requests
     * @return RuntimeWiring
     */
    private RuntimeWiring buildWiring() {
        return RuntimeWiring.newRuntimeWiring()
                .type(newTypeWiring("Query")
                        .dataFetcher("authUser", userDataFetcher.getAuthUser)
                        .dataFetcher("userByUsername", userDataFetcher.getUserByUsername)
                        .dataFetcher("allUsers", userDataFetcher.getAllUsers)
                        .dataFetcher("allChannels", channelDataFetcher.getAllChannels)
                        .dataFetcher("channelByName", channelDataFetcher.getChannelByName)
                )
                .type(newTypeWiring("Mutation")
                        .dataFetcher("login", authenticationFetcher.doLoginDataFetcher)
                        .dataFetcher("refreshAccessToken", authenticationFetcher.doRefreshAccessToken)
                        .dataFetcher("createUser", userDataFetcher.createUser)
                        .dataFetcher("updateUser", userDataFetcher.updateUser)
                        .dataFetcher("deleteUser", userDataFetcher.deleteUser)
                        .dataFetcher("createChannel", channelDataFetcher.createChannel)
                        .dataFetcher("deleteChannel", channelDataFetcher.deleteChannel)
                        .dataFetcher("updateChannel", channelDataFetcher.updateChannel)
                )
                .build();
    }
}
