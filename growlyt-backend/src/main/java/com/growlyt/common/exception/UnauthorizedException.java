package com.growlyt.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when authentication is required but not provided or invalid.
 */
public class UnauthorizedException extends BusinessException {

    private static final String CODE = "UNAUTHORIZED";

    public UnauthorizedException(String message) {
        super(CODE, message, HttpStatus.UNAUTHORIZED);
    }

    public UnauthorizedException() {
        super(CODE, "Authentication required", HttpStatus.UNAUTHORIZED);
    }
}
