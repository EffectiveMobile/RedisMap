package org.redis.serializer;

import com.fasterxml.jackson.databind.ObjectMapper;

public class JacksonSerializer<T> implements Serializer<T> {

    private final Class<T> type;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public JacksonSerializer(Class<T> type) {
        this.type = type;
    }

    @Override
    public String serialize(T value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            throw new IllegalArgumentException("Serialize error", e);
        }
    }

    @Override
    public T deserialize(String string) {
        try {
            return objectMapper.readValue(string, type);
        } catch (Exception e) {
            throw new IllegalArgumentException("Deserialize error", e);
        }
    }
}
