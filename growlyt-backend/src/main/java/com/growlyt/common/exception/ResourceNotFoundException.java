package com.growlyt.common.exception;

import org.springframework.http.HttpStatus;

import java.util.UUID;

/**
 * Exception thrown when a requested resource is not found.
 */
public class ResourceNotFoundException extends BusinessException {

    private static final String CODE = "NOT_FOUND";

    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(CODE,
                String.format("%s with %s '%s' not found", resourceName, fieldName, fieldValue),
                HttpStatus.NOT_FOUND);
    }

    public ResourceNotFoundException(String resourceName, UUID id) {
        super(CODE,
                String.format("%s with ID '%s' not found", resourceName, id),
                HttpStatus.NOT_FOUND);
    }

    public ResourceNotFoundException(String message) {
        super(CODE, message, HttpStatus.NOT_FOUND);
    }
}
