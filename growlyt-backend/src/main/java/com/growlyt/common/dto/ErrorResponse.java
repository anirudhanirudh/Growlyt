package com.growlyt.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Standard error response format for API errors.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Standard error response")
public class ErrorResponse {

    @Schema(description = "Error code for programmatic handling", example = "VALIDATION_ERROR")
    private String code;

    @Schema(description = "Human-readable error message", example = "Request validation failed")
    private String message;

    @Builder.Default
    @Schema(description = "Detailed field-level errors")
    private List<FieldError> details = new ArrayList<>();

    @Schema(description = "Trace ID for support reference", example = "abc123def456")
    private String traceId;

    @Schema(description = "Error timestamp", example = "2024-12-20T10:30:00Z")
    private Instant timestamp;

    /**
     * Represents a field-level validation error.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Field-level error detail")
    public static class FieldError {

        @Schema(description = "Field name that failed validation", example = "email")
        private String field;

        @Schema(description = "Error message for the field", example = "must be a valid email address")
        private String error;

        @Schema(description = "The rejected value that caused the error", example = "not-an-email")
        private Object rejectedValue;
    }

    /**
     * Create an error response with code and message.
     */
    public static ErrorResponse of(String code, String message) {
        return ErrorResponse.builder()
                .code(code)
                .message(message)
                .timestamp(Instant.now())
                .build();
    }

    /**
     * Create an error response with code, message, and trace ID.
     */
    public static ErrorResponse of(String code, String message, String traceId) {
        return ErrorResponse.builder()
                .code(code)
                .message(message)
                .traceId(traceId)
                .timestamp(Instant.now())
                .build();
    }

    /**
     * Add a field error to the response.
     */
    public ErrorResponse addFieldError(String field, String error, Object rejectedValue) {
        if (this.details == null) {
            this.details = new ArrayList<>();
        }
        this.details.add(FieldError.builder()
                .field(field)
                .error(error)
                .rejectedValue(rejectedValue)
                .build());
        return this;
    }
}
