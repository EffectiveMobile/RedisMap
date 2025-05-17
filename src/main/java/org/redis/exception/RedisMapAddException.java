package org.redis.exception;

public class RedisMapAddException extends RuntimeException {

    public RedisMapAddException(String message) {
        super(message);
    }

    public RedisMapAddException(String message, Throwable cause) {
        super(message, cause);
    }
}
