package ch.supsi.minigit.backend.dataaccess;

import ch.supsi.minigit.backend.business.entity.Repository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.nio.file.Path;

//Like as a static class has not to be instantiated
public class Serializer {
    private Serializer(){}

    //JavaTimeModule is needed to handle LocalDateTime (e.g. File.lastModified), dates are written as ISO strings
    private static ObjectMapper createMapper(){
        return new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .enable(SerializationFeature.INDENT_OUTPUT);
    }

    public static <T> String serialize(T objectToSerialize){
        try {
            return createMapper().writeValueAsString(objectToSerialize);
        } catch (JsonProcessingException e){
            throw new IllegalArgumentException("Unable to serialize saved game", e);
        }
    }

    public static <T> T deserialize(String file, Class<T> targetType){
        try {
            return createMapper().readValue(file, targetType);
        } catch (JsonProcessingException e){
            throw new IllegalArgumentException("Unable to deserialize saved game", e);
        }
    }
}
