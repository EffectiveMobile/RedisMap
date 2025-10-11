package org.redis;

public class SavingKeyValueErrorException extends RuntimeException {
    public SavingKeyValueErrorException(String message) {
        super(message);
    }
}
