package org.redis.serializer;

public class StringSerializer implements Serializer<String> {
    @Override
    public String serialize(String value) {
        return value;
    }

    @Override
    public String deserialize(String string) {
        return string;
    }
}
