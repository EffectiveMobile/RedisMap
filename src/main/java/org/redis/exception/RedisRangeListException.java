package org.redis.exception;

public class RedisRangeListException extends RuntimeException {
    public RedisRangeListException(String message) {
        super(message);
    }
}
