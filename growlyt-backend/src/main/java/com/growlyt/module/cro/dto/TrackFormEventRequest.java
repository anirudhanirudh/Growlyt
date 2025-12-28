package com.growlyt.module.cro.dto;

import com.growlyt.module.cro.entity.FormEventType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Request DTO for tracking form events.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Track form event request")
public class TrackFormEventRequest {

    @NotNull(message = "Website ID is required")
    @Schema(description = "Website ID")
    private UUID websiteId;

    @NotBlank(message = "Form ID is required")
    @Size(max = 255, message = "Form ID must be less than 255 characters")
    @Schema(description = "Form ID")
    private String formId;

    @NotBlank(message = "Visitor ID is required")
    @Size(max = 100, message = "Visitor ID must be less than 100 characters")
    @Schema(description = "Visitor ID")
    private String visitorId;

    @Size(max = 100, message = "Session ID must be less than 100 characters")
    @Schema(description = "Session ID")
    private String sessionId;

    @NotNull(message = "Event type is required")
    @Schema(description = "Event type")
    private FormEventType eventType;

    @Size(max = 100, message = "Field name must be less than 100 characters")
    @Schema(description = "Field name")
    private String fieldName;

    @Size(max = 50, message = "Field type must be less than 50 characters")
    @Schema(description = "Field type")
    private String fieldType;

    @Min(value = 0, message = "Time spent must be non-negative")
    @Schema(description = "Time spent on field (ms)")
    private Integer timeSpent;

    @Size(max = 500, message = "Error message must be less than 500 characters")
    @Schema(description = "Error message")
    private String errorMessage;

    @Size(max = 2000, message = "Page URL must be less than 2000 characters")
    @Schema(description = "Page URL")
    private String pageUrl;
}
