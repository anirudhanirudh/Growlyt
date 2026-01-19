package com.growlyt.module.sales.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO for call queue item.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CallQueueResponse {
    private UUID id;
    private LeadSummary lead;
    private AgentSummary agent;
    private ScriptSummary script;

    private Integer priority;
    private Instant scheduledAt;
    private Integer maxAttempts;
    private Integer attemptNumber;

    private String status;
    private String statusDisplayName;
    private Instant lastAttemptAt;
    private Instant nextAttemptAt;

    private UUID resultCallId;
    private Instant createdAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LeadSummary {
        private UUID id;
        private String name;
        private String company;
        private String phone;
        private Integer score;
        private String priority;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AgentSummary {
        private UUID id;
        private String name;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ScriptSummary {
        private UUID id;
        private String name;
        private String type;
    }
}
