package com.growlyt.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Exception thrown when rate limit is exceeded.
 */
@Getter
public class RateLimitExceededException extends BusinessException {

    private static final String CODE = "RATE_LIMITED";

    private final int retryAfterSeconds;

    public RateLimitExceededException(int retryAfterSeconds) {
        super(CODE,
                String.format("Rate limit exceeded. Please retry after %d seconds", retryAfterSeconds),
                HttpStatus.TOO_MANY_REQUESTS);
        this.retryAfterSeconds = retryAfterSeconds;
    }

    public RateLimitExceededException(String message, int retryAfterSeconds) {
        super(CODE, message, HttpStatus.TOO_MANY_REQUESTS);
        this.retryAfterSeconds = retryAfterSeconds;
    }
}
