package org.redis.exception;

public class RedisMapRemoveException extends RuntimeException {

    public RedisMapRemoveException(String message) {
        super(message);
    }

    public RedisMapRemoveException(String message, Throwable cause) {
        super(message, cause);
    }
}
