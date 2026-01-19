package com.growlyt.module.sales.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Request DTO for initiating a voice call.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InitiateCallRequest {

    @NotNull(message = "Sales lead ID is required")
    private UUID leadId;

    private UUID agentId;
    private UUID scriptId;
    private String fromNumber;
    private Boolean recordCall;
    private String callbackUrl;
    private Map<String, Object> metadata;
    private Instant scheduledAt;

    private CallOptions options;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CallOptions {
        private Integer maxDurationSeconds;
        private boolean leaveVoicemail;
        private boolean recordCall;
        private boolean transcribeCall;
    }
}
