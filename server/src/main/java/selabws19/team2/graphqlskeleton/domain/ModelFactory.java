package selabws19.team2.graphqlskeleton.domain;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.TypeFactory;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.domain.authentication.data.model.RefreshTokenDomain;
import selabws19.team2.graphqlskeleton.infrastructure.model.RefreshToken;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;

@Component
public class ModelFactory {
    private ObjectMapper mapper = new ObjectMapper();

    @PostConstruct
    private void init() {
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public <To, From> To create(From object, Class<To> c) {
        try {
            String json = mapper.writeValueAsString(object);
            return mapper.readValue(json, c);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }

        try {
            return c.newInstance();
        } catch (InstantiationException | IllegalAccessException e) {
            e.printStackTrace();
        }
        return null;
    }

    public <To, From> List<To> createList(List<From> object, Class<To> c) {
        try {
            String json  = mapper.writeValueAsString(object);
            TypeFactory typeFactory = mapper.getTypeFactory();
            return mapper.readValue(json, typeFactory.constructCollectionType(List.class, c));
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }
}
