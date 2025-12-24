package com.growlyt.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when access is denied due to insufficient permissions.
 */
public class ForbiddenException extends BusinessException {

    private static final String CODE = "FORBIDDEN";

    public ForbiddenException(String message) {
        super(CODE, message, HttpStatus.FORBIDDEN);
    }

    public ForbiddenException() {
        super(CODE, "You do not have permission to perform this action", HttpStatus.FORBIDDEN);
    }

    public ForbiddenException(String action, String resource) {
        super(CODE,
                String.format("You do not have permission to %s this %s", action, resource),
                HttpStatus.FORBIDDEN);
    }
}
