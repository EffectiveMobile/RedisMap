package org.redis.exception;

public class RedisMapClearException extends RuntimeException {

    public RedisMapClearException(String message) {
        super(message);
    }

    public RedisMapClearException(String message, Throwable cause) {
        super(message, cause);
    }
}
