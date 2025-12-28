package com.growlyt.module.cro.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

/**
 * Request DTO for tracking experiment events.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Track event request")
public class TrackEventRequest {

    @NotNull(message = "Experiment ID is required")
    @Schema(description = "Experiment ID")
    private UUID experimentId;

    @NotBlank(message = "Visitor ID is required")
    @Size(max = 100, message = "Visitor ID must be less than 100 characters")
    @Schema(description = "Visitor ID")
    private String visitorId;

    @Size(max = 100, message = "Session ID must be less than 100 characters")
    @Schema(description = "Session ID")
    private String sessionId;

    @NotBlank(message = "Event type is required")
    @Pattern(regexp = "^(impression|click|conversion|goal_\\w+)$",
             message = "Invalid event type")
    @Schema(description = "Event type: impression, click, conversion, goal_*")
    private String eventType;

    @DecimalMin(value = "0", message = "Event value must be non-negative")
    @Schema(description = "Event value (e.g., revenue)")
    private BigDecimal eventValue;

    @Size(max = 2000, message = "Page URL must be less than 2000 characters")
    @Schema(description = "Page URL")
    private String pageUrl;

    @Schema(description = "Additional metadata")
    private Map<String, Object> metadata;
}
