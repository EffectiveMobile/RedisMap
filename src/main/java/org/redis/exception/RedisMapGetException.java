package org.redis.exception;

public class RedisMapGetException extends RuntimeException {

    public RedisMapGetException(String message) {
        super(message);
    }

    public RedisMapGetException(String message, Throwable cause) {
        super(message, cause);
    }
}
