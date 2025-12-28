package com.growlyt.module.cro.dto;

import com.growlyt.module.cro.entity.DeviceType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for session recordings.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Session recording details")
public class SessionRecordingResponse {

    @Schema(description = "Recording ID")
    private UUID id;

    @Schema(description = "Website ID")
    private UUID websiteId;

    @Schema(description = "Visitor ID")
    private String visitorId;

    @Schema(description = "Session ID")
    private String sessionId;

    @Schema(description = "Session start time")
    private Instant startedAt;

    @Schema(description = "Session end time")
    private Instant endedAt;

    @Schema(description = "Duration in seconds")
    private Integer durationSeconds;

    @Schema(description = "Number of pages visited")
    private Integer pageCount;

    @Schema(description = "Entry page URL")
    private String entryPage;

    @Schema(description = "Exit page URL")
    private String exitPage;

    @Schema(description = "Device type")
    private DeviceType deviceType;

    @Schema(description = "Browser")
    private String browser;

    @Schema(description = "Operating system")
    private String os;

    @Schema(description = "Country code")
    private String country;

    @Schema(description = "City")
    private String city;

    @Schema(description = "Did the visitor convert")
    private Boolean converted;

    @Schema(description = "Conversion value")
    private BigDecimal conversionValue;

    @Schema(description = "Frustration score 0-100")
    private Integer frustrationScore;

    @Schema(description = "Is starred for later")
    private Boolean isStarred;

    @Schema(description = "Tags")
    private List<String> tags;

    @Schema(description = "Metadata")
    private Map<String, Object> metadata;

    @Schema(description = "Event count")
    private Integer eventCount;
}
