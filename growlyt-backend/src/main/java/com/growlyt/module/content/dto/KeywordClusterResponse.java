package com.growlyt.module.content.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KeywordClusterResponse {
    private UUID id;
    private String name;
    private String slug;
    private String description;
    private String status;

    private KeywordSummary pillarKeyword;
    private ArticleSummary pillarArticle;
    private List<KeywordSummary> keywords;

    private ClusterMetrics metrics;

    private Instant createdAt;
    private Instant updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class KeywordSummary {
        private UUID id;
        private String keyword;
        private Integer searchVolume;
        private Integer keywordDifficulty;
        private Boolean hasContent;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ArticleSummary {
        private UUID id;
        private String title;
        private String status;
        private String url;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ClusterMetrics {
        private Integer totalSearchVolume;
        private BigDecimal averageDifficulty;
        private Integer keywordCount;
        private Integer contentCoverage;
        private Integer articlesPublished;
        private Integer articlesInProgress;
    }
}
