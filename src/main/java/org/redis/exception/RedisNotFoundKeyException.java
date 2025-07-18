package org.redis.exception;

public class RedisNotFoundKeyException extends RuntimeException{
    public RedisNotFoundKeyException(String message) {
        super(message);
    }
}
