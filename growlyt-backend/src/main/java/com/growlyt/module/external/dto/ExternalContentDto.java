package com.growlyt.module.external.dto;

import com.growlyt.module.content.entity.ContentType;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * DTOs for External Site Content Integration (BE-348).
 */
public class ExternalContentDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GenerateRequest {
        private UUID briefId;
        private UUID targetKeywordId;
        private ContentType contentType;
        private GenerationOptions options;
        private boolean autoPublish;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GenerationOptions {
        private String tone;
        private Integer targetWordCount;
        private Boolean includeImages;
        private String imageStyle;
        private Boolean includeFaq;
        private Integer faqCount;
        private Boolean includeStats;
        private Boolean citeSources;
        private Boolean internalLinkingEnabled;
        private Map<String, Object> customSettings;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GenerationResponse {
        private UUID taskId;
        private String status;
        private String message;
        private Integer progress;
        private UUID externalSiteId;
        private boolean autoPublishEnabled;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateBriefRequest {
        @NotNull
        private String title;
        private UUID targetKeywordId;
        private ContentType contentType;
        private String description;
        private OutlineRequest outline;
        private List<String> targetAudience;
        private String tone;
        private Integer targetWordCount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OutlineRequest {
        private List<SectionRequest> sections;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SectionRequest {
        private String heading;
        private List<String> points;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BriefResponse {
        private UUID id;
        private UUID organizationId;
        private UUID externalSiteId;
        private String title;
        private UUID targetKeywordId;
        private String targetKeyword;
        private ContentType contentType;
        private String description;
        private Object outline;
        private String status;
        private Instant createdAt;
        private Instant updatedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CalendarRequest {
        private YearMonth month;
        private Integer year;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CalendarResponse {
        private UUID externalSiteId;
        private String externalSiteName;
        private YearMonth month;
        private List<CalendarEntry> entries;
        private CalendarStats stats;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CalendarEntry {
        private UUID id;
        private String title;
        private ContentType contentType;
        private String status;
        private Instant scheduledAt;
        private Instant publishedAt;
        private UUID articleId;
        private UUID briefId;
        private String targetKeyword;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CalendarStats {
        private int totalScheduled;
        private int published;
        private int inProgress;
        private int draft;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class KeywordResearchRequest {
        @NotNull
        private String seedKeyword;
        private String locale;
        private Integer limit;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class KeywordResearchResponse {
        private UUID externalSiteId;
        private String domain;
        private String seedKeyword;
        private List<KeywordResult> keywords;
        private int totalResults;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class KeywordResult {
        private String keyword;
        private Integer searchVolume;
        private Double difficulty;
        private Double cpc;
        private String intent;
        private String trend;
        private List<String> relatedKeywords;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class KeywordClusterResponse {
        private UUID externalSiteId;
        private List<ClusterGroup> clusters;
        private int totalKeywords;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ClusterGroup {
        private UUID id;
        private String name;
        private String pillarKeyword;
        private List<String> keywords;
        private int totalSearchVolume;
        private Double avgDifficulty;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RefreshAnalysisRequest {
        private Integer daysThreshold;
        private Integer minWordCount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RefreshAnalysisResponse {
        private UUID externalSiteId;
        private List<RefreshCandidate> candidates;
        private int totalCandidates;
        private RefreshSummary summary;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RefreshCandidate {
        private UUID pageId;
        private String url;
        private String title;
        private Instant lastModified;
        private Integer daysSinceUpdate;
        private Integer wordCount;
        private Double performanceScore;
        private String refreshPriority;
        private List<String> refreshReasons;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RefreshSummary {
        private int highPriority;
        private int mediumPriority;
        private int lowPriority;
        private double avgDaysSinceUpdate;
    }
}
