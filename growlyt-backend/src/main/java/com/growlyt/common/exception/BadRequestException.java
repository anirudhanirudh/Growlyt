package com.growlyt.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception for bad request errors (HTTP 400).
 */
public class BadRequestException extends BusinessException {

    public BadRequestException(String message) {
        super("BAD_REQUEST", message, HttpStatus.BAD_REQUEST);
    }

    public BadRequestException(String code, String message) {
        super(code, message, HttpStatus.BAD_REQUEST);
    }

    public BadRequestException(String message, Throwable cause) {
        super("BAD_REQUEST", message, HttpStatus.BAD_REQUEST, cause);
    }
}
