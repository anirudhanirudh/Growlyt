package com.growlyt.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when a resource conflict occurs (e.g., duplicate resource).
 */
public class ConflictException extends BusinessException {

    private static final String CODE = "CONFLICT";

    public ConflictException(String message) {
        super(CODE, message, HttpStatus.CONFLICT);
    }

    public ConflictException(String resourceName, String fieldName, Object fieldValue) {
        super(CODE,
                String.format("%s with %s '%s' already exists", resourceName, fieldName, fieldValue),
                HttpStatus.CONFLICT);
    }
}
