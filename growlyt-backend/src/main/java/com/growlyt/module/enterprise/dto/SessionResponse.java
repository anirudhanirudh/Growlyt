package com.growlyt.module.enterprise.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Active session response")
public class SessionResponse {

    private UUID id;
    private String sessionId;
    private String deviceType;
    private String browser;
    private String os;
    private String ipAddress;
    private Map<String, Object> location;
    private String authMethod;
    private boolean isCurrent;
    private Instant startedAt;
    private Instant lastActivityAt;
    private long durationMinutes;
}
