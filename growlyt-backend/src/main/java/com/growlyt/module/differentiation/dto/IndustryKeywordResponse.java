package com.growlyt.module.differentiation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for industry keyword.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IndustryKeywordResponse {

    private UUID id;
    private UUID industryId;
    private String keyword;
    private Integer searchVolume;
    private Integer keywordDifficulty;
    private BigDecimal cpc;
    private String intent;
    private String funnelStage;
    private String contentTypeSuggestion;
    private Map<String, Integer> seasonalTrend;
    private Boolean isVerified;
    private Instant createdAt;
}
