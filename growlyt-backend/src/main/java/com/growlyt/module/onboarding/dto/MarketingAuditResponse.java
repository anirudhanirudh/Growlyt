package com.growlyt.module.onboarding.dto;

import com.growlyt.module.onboarding.entity.AuditStatus;
import com.growlyt.module.onboarding.entity.AuditType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for Marketing Audit.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MarketingAuditResponse {

    private UUID id;
    private UUID organizationId;
    private UUID businessProfileId;

    private String auditUrl;
    private AuditType auditType;

    // Scores
    private Integer overallScore;
    private String grade;
    private ScoresDto scores;

    // Detailed Results
    private Map<String, Object> seoResults;
    private Map<String, Object> contentResults;
    private Map<String, Object> technicalResults;
    private Map<String, Object> mobileResults;
    private Map<String, Object> performanceResults;
    private Map<String, Object> uxResults;
    private Map<String, Object> conversionResults;
    private Map<String, Object> socialResults;
    private Map<String, Object> localSeoResults;

    // Recommendations
    private List<RecommendationDto> recommendations;
    private List<RecommendationDto> quickWins;
    private List<RecommendationDto> longTermImprovements;

    // Competitor Data
    private List<Map<String, Object>> competitorsAnalyzed;
    private Map<String, Object> benchmarkComparison;

    // Meta
    private Integer pagesAnalyzed;

    // Status
    private AuditStatus status;
    private String errorMessage;
    private Integer processingTimeMs;

    // Cache
    private boolean cacheValid;
    private Instant cachedUntil;

    // Timestamps
    private Instant createdAt;
    private Instant completedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ScoresDto {
        private Integer seo;
        private Integer content;
        private Integer technical;
        private Integer mobile;
        private Integer performance;
        private Integer ux;
        private Integer conversion;
        private Integer social;
        private Integer localSeo;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RecommendationDto {
        private String priority;
        private String category;
        private String issue;
        private String recommendation;
        private String impact;
        private String effort;
        private String estimatedTime;
    }
}
