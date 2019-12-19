package selabws19.team2.graphqlskeleton.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.module.SimpleModule;
import graphql.schema.GraphQLScalarType;
import graphql.servlet.core.ApolloScalars;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import selabws19.team2.graphqlskeleton.application.PartDeserializer;

import javax.servlet.http.Part;

/**
 * Configuration to initialize upload with GraphQL
 * <a href="https://stackoverflow.com/questions/57372259/how-to-upload-files-with-graphql-java">Source</a>
 */
@Configuration
public class GraphqlConfig {
    /**
     * Configure GraphQLScalarType for Upload
     * @return GraphQLScalarType
     */
    @Bean
    public GraphQLScalarType uploadScalarDefine() {
        return ApolloScalars.Upload;
    }

    /**
     * Register configured jackson deserializer for javax.servlet.http.Part to ObjectMapper
     * @return ObjectMapper
     */
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
        SimpleModule module = new SimpleModule();
        module.addDeserializer(Part.class, new PartDeserializer());
        objectMapper.registerModule(module);
        return objectMapper;
    }
}
