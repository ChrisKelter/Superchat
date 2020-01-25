package selabws19.team2.graphqlskeleton.domain;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.TypeFactory;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Factory for deep copy of objects
 * @author Christopher Kelter
 * @version 2.0
 */
public class ModelFactory {
    private static ObjectMapper mapper = new ObjectMapper();

    static {
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    /**
     * Copies the object to another object
     * @param object to copy
     * @param c cass name of target class
     * @param <To> target class
     * @param <From> source class
     * @return Object of Class To
     */
    public static  <To, From> To create(From object, Class<To> c) {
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

    /**
     * Copies the List of objects to another List of objects
     * @param object list to copy
     * @param c cass name of target class
     * @param <To> target class
     * @param <From> source class
     * @return List of objects of Class To
     */
    public static  <To, From> List<To> createList(List<From> object, Class<To> c) {
        try {
            String json  = mapper.writeValueAsString(object);
            TypeFactory typeFactory = mapper.getTypeFactory();
            return mapper.readValue(json, typeFactory.constructCollectionType(List.class, c));
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    /**
     * Copies the Set of objects to another Set of objects
     * @param object set to copy
     * @param c cass name of target class
     * @param <To> target class
     * @param <From> source class
     * @return Set of objects of Class To
     */
    public static  <To, From> Set<To> createSet(Set<From> object, Class<To> c) {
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
