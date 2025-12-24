package com.growlyt.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when a downstream service is unavailable.
 */
public class ServiceUnavailableException extends BusinessException {

    private static final String CODE = "SERVICE_UNAVAILABLE";

    public ServiceUnavailableException(String serviceName) {
        super(CODE,
                String.format("%s service is currently unavailable. Please try again later.", serviceName),
                HttpStatus.SERVICE_UNAVAILABLE);
    }

    public ServiceUnavailableException(String serviceName, Throwable cause) {
        super(CODE,
                String.format("%s service is currently unavailable. Please try again later.", serviceName),
                HttpStatus.SERVICE_UNAVAILABLE,
                cause);
    }
}
