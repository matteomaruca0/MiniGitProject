package ch.supsi.minigit.backend.serializer;

import ch.supsi.minigit.backend.dataaccess.json.EntityMixInModule;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

public class Serializer {
    private Serializer(){}

    private static ObjectMapper createMapper(){
        return new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .registerModule(new EntityMixInModule())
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
