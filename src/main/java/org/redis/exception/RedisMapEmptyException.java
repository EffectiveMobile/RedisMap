package org.redis.exception;

public class RedisMapEmptyException extends RuntimeException {

    public RedisMapEmptyException(String message) {
        super(message);
    }

    public RedisMapEmptyException(String message, Throwable cause) {
        super(message, cause);
    }
}
