package ch.supsi.minigit.backend.dataaccess;

import ch.supsi.minigit.backend.business.entity.Repository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.*;

import java.nio.file.Path;

//Like as a static class has not to be instantiated
public class Serializer {
    private Serializer(){}

    public static <T> String serialize(T objectToSerialize){
        try {
            return new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT).writeValueAsString(objectToSerialize);
        } catch (JsonProcessingException e){
            throw new IllegalArgumentException("Unable to serialize saved game", e);
        }
    }

    public static <T> T deserialize(String file, Class<T> targetType){
        try {
            return new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT).readValue(file, targetType);
        } catch (JsonProcessingException e){
            throw new IllegalArgumentException("Unable to deserialize saved game", e);
        }
    }
}
