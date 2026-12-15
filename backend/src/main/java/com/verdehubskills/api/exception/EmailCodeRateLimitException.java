package com.verdehubskills.api.exception;

public class EmailCodeRateLimitException extends RuntimeException {
    public EmailCodeRateLimitException(String message) {
        super(message);
    }
}
