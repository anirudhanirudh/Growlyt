package com.growlyt.module.cro.dto;

import com.growlyt.module.cro.entity.DeviceType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Request DTO for tracking heatmap events.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Track heatmap event request")
public class TrackHeatmapEventRequest {

    @NotNull(message = "Website ID is required")
    @Schema(description = "Website ID")
    private UUID websiteId;

    @NotBlank(message = "Page URL is required")
    @Size(max = 2000, message = "Page URL must be less than 2000 characters")
    @Schema(description = "Page URL")
    private String pageUrl;

    @NotBlank(message = "Visitor ID is required")
    @Size(max = 100, message = "Visitor ID must be less than 100 characters")
    @Schema(description = "Visitor ID")
    private String visitorId;

    @Size(max = 100, message = "Session ID must be less than 100 characters")
    @Schema(description = "Session ID")
    private String sessionId;

    @NotBlank(message = "Event type is required")
    @Pattern(regexp = "^(click|scroll|move)$", message = "Invalid event type")
    @Schema(description = "Event type: click, scroll, move")
    private String eventType;

    @Min(value = 0, message = "X position must be non-negative")
    @Schema(description = "X position")
    private Integer xPosition;

    @Min(value = 0, message = "Y position must be non-negative")
    @Schema(description = "Y position")
    private Integer yPosition;

    @Min(value = 1, message = "Viewport width must be positive")
    @Schema(description = "Viewport width")
    private Integer viewportWidth;

    @Min(value = 1, message = "Viewport height must be positive")
    @Schema(description = "Viewport height")
    private Integer viewportHeight;

    @Min(value = 1, message = "Page height must be positive")
    @Schema(description = "Page height")
    private Integer pageHeight;

    @Size(max = 500, message = "Element selector must be less than 500 characters")
    @Schema(description = "Element selector")
    private String elementSelector;

    @Schema(description = "Device type")
    private DeviceType deviceType = DeviceType.DESKTOP;
}
