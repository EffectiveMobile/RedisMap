package org.redis.exception;

public class RedisMapContainsException extends RuntimeException {

    public RedisMapContainsException(String message) {
        super(message);
    }

    public RedisMapContainsException(String message, Throwable cause) {
        super(message, cause);
    }
}
