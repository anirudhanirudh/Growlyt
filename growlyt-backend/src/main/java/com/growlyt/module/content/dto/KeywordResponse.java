package com.growlyt.module.content.dto;

import com.growlyt.module.content.entity.KeywordPriority;
import com.growlyt.module.content.entity.SearchIntent;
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
public class KeywordResponse {
    private UUID id;
    private String keyword;
    private Integer searchVolume;
    private Integer keywordDifficulty;
    private BigDecimal cpc;
    private SearchIntent searchIntent;
    private String trend;
    private List<String> serpFeatures;
    private Integer serpPosition;
    private KeywordPriority priority;
    private Boolean isTracked;
    private Integer positionChange;
    private String source;

    private ClusterSummary cluster;
    private ArticleSummary targetArticle;

    private Instant discoveredAt;
    private Instant lastSerpCheck;
    private Instant updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ClusterSummary {
        private UUID id;
        private String name;
        private String slug;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ArticleSummary {
        private UUID id;
        private String title;
        private String slug;
        private String status;
    }
}
