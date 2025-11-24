package org.redis.serializer;

public interface Serializer<T> {

    String serialize(T value);

    T deserialize(String string);
}

