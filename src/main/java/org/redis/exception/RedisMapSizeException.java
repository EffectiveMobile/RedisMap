package org.redis.exception;

public class RedisMapSizeException extends RuntimeException {

    public RedisMapSizeException(String message) {
        super(message);
    }

    public RedisMapSizeException(String message, Throwable cause) {
        super(message, cause);
    }
}
