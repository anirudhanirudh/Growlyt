package com.growlyt.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.util.ArrayList;
import java.util.List;

/**
 * Exception thrown when request validation fails.
 */
@Getter
public class ValidationException extends BusinessException {

    private static final String CODE = "VALIDATION_ERROR";

    private final List<FieldValidationError> fieldErrors;

    public ValidationException(String message) {
        super(CODE, message, HttpStatus.BAD_REQUEST);
        this.fieldErrors = new ArrayList<>();
    }

    public ValidationException(String message, List<FieldValidationError> fieldErrors) {
        super(CODE, message, HttpStatus.BAD_REQUEST);
        this.fieldErrors = fieldErrors != null ? fieldErrors : new ArrayList<>();
    }

    public ValidationException addFieldError(String field, String error, Object rejectedValue) {
        this.fieldErrors.add(new FieldValidationError(field, error, rejectedValue));
        return this;
    }

    public record FieldValidationError(String field, String error, Object rejectedValue) {
    }
}
