package selabws19.team2.graphqlskeleton.application;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import javax.servlet.http.Part;
import java.io.IOException;

/**
 * Configure a jackson deserializer for javax.servlet.http.Part
 * <a href="https://stackoverflow.com/questions/57372259/how-to-upload-files-with-graphql-java"></a>
 * @author Christopher Kelter
 * @version 1.0
 */
public class PartDeserializer extends JsonDeserializer {
    @Override
    public Part deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JsonProcessingException {

        return null;
    }
}
