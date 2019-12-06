package selabws19.team2.graphqlskeleton.domain;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.TypeFactory;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
            return c.getDeclaredConstructor().newInstance();
        } catch (InstantiationException | IllegalAccessException | NoSuchMethodException | InvocationTargetException e) {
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

    public <To, From> Set<To> createSet(Set<From> object, Class<To> c) {
        try {
            String json  = mapper.writeValueAsString(object);
            TypeFactory typeFactory = mapper.getTypeFactory();
            return mapper.readValue(json, typeFactory.constructCollectionType(Set.class, c));
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
        return new HashSet<>();
    }
}
