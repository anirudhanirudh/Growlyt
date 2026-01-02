package com.growlyt.module.differentiation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for autopilot execution.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AutopilotExecutionResponse {

    private UUID id;
    private UUID autopilotConfigId;
    private UUID organizationId;
    private String executionType;
    private UUID triggeredByRuleId;
    private String triggeredByRuleName;
    private String selectedKeyword;
    private String keywordSource;
    private UUID articleId;
    private String articleTitle;
    private UUID briefId;
    private String status;
    private String resultMessage;
    private Integer tokensUsed;
    private Integer executionTimeMs;
    private Integer seoScoreAchieved;
    private Map<String, Object> qualityChecks;
    private Boolean wasAutoPublished;
    private Instant startedAt;
    private Instant completedAt;
    private Instant createdAt;
}
