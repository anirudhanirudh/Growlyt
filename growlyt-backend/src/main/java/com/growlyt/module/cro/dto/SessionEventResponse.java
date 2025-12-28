package com.growlyt.module.cro.dto;

import com.growlyt.module.cro.entity.SessionEventType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for session events.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Session event details")
public class SessionEventResponse {

    @Schema(description = "Event ID")
    private UUID id;

    @Schema(description = "Sequence number")
    private Integer sequenceNumber;

    @Schema(description = "Timestamp offset in ms from session start")
    private Integer timestampOffset;

    @Schema(description = "Event type")
    private SessionEventType eventType;

    @Schema(description = "Event data")
    private Map<String, Object> eventData;
}
