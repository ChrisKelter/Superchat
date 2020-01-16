package selabws19.team2.graphqlskeleton.application;

import com.coxautodev.graphql.tools.SchemaParser;
import com.google.common.base.Charsets;
import com.google.common.io.Resources;
import graphql.GraphQL;
import graphql.execution.SubscriptionExecutionStrategy;
import graphql.schema.GraphQLSchema;
import graphql.servlet.core.ApolloScalars;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.application.resolver.*;
import selabws19.team2.graphqlskeleton.domain.log.LogResolver;
import selabws19.team2.graphqlskeleton.application.resolver.AuthenticationResolver;
import selabws19.team2.graphqlskeleton.application.resolver.ChannelResolver;
import selabws19.team2.graphqlskeleton.application.resolver.TestResolver;
import selabws19.team2.graphqlskeleton.application.resolver.UserResolver;
import selabws19.team2.graphqlskeleton.data.tag.TagResolver;
import selabws19.team2.graphqlskeleton.application.resolver.LogResolver;
import selabws19.team2.graphqlskeleton.domain.messaging.MessageResolver;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.net.URL;

/**
 * GraphQLProvider is the entry point of the GraphQL Server
 * Creates an GraphQL instance, reads the schema file and
 * registers resolvers for requests
 * <a href="https://www.graphql-java.com/tutorials/getting-started-with-spring-boot/">Source</a>
 *
 * @author Christopher Kelter
 * @version 1.1
 */
@Component
public class GraphQLProvider {
    private GraphQL graphQL;

    private final UserResolver userResolver;
    private final AuthenticationResolver authenticationResolver;
    private final ChannelResolver channelResolver;
    private final TestResolver testResolver;
    private final TagResolver tagResolver;
    private final MessageResolver messageResolver;
    private final LogResolver logResolver;
    private final SystemSettingsResolver systemSettingsResolver;

    public GraphQLProvider(
            UserResolver userResolver,
            AuthenticationResolver authenticationResolver,
            ChannelResolver channelResolver,
            TagResolver tagResolver,
            MessageResolver messageResolver,
            TestResolver testResolver,
            LogResolver logResolver,
            SystemSettingsResolver systemSettingsResolver
    )
    {
        this.userResolver = userResolver;
        this.authenticationResolver = authenticationResolver;
        this.channelResolver = channelResolver;
        this.testResolver = testResolver;
        this.tagResolver = tagResolver;
        this.messageResolver = messageResolver;
        this.logResolver = logResolver;
        this.systemSettingsResolver = systemSettingsResolver;
    }

    @Bean
    public GraphQL graphQL() {
        return graphQL;
    }

    @PostConstruct
    public void init() throws IOException {
        URL url = Resources.getResource("schema.graphqls");
        String sdl = Resources.toString(url, Charsets.UTF_8);
        GraphQLSchema graphQLSchema = buildSchema(sdl);
        this.graphQL = GraphQL
                .newGraphQL(graphQLSchema)
                .subscriptionExecutionStrategy(new SubscriptionExecutionStrategy())
                .build();

    }

    private GraphQLSchema buildSchema(String sdl) {
        return SchemaParser.newParser()
                .schemaString(sdl)
                .scalars(ApolloScalars.Upload)
                .resolvers(
                        userResolver,
                        authenticationResolver,
                        channelResolver,
                        testResolver,
                        logResolver,
                        tagResolver,
                        messageResolver,
                        systemSettingsResolver
                )
                .build()
                .makeExecutableSchema();
    }


}
