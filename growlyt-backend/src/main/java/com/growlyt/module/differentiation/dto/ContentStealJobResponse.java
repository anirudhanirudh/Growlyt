package com.growlyt.module.differentiation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for content steal job.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContentStealJobResponse {

    private UUID id;
    private UUID organizationId;
    private UUID competitorId;
    private String competitorName;

    // Source Info
    private String sourceUrl;
    private String sourceTitle;
    private String sourceKeyword;
    private Integer sourceWordCount;
    private Integer sourceHeadingsCount;
    private LocalDate sourcePublishDate;
    private Integer sourcePosition;
    private Integer sourceEstimatedTraffic;

    // Generation Settings
    private String improvementStrategy;
    private Integer targetWordCount;
    private List<String> additionalSections;
    private Boolean includeStatistics;
    private Boolean includeExamples;
    private Boolean updateYearReferences;

    // Output
    private UUID generatedArticleId;
    private String generatedArticleTitle;
    private UUID generatedBriefId;

    // Improvements
    private Map<String, Object> improvements;

    // Status
    private String status;
    private String statusMessage;

    // Quality Comparison
    private Integer ourSeoScore;
    private Integer theirSeoScore;
    private Integer improvementScore;

    private Instant createdAt;
    private Instant completedAt;
}
