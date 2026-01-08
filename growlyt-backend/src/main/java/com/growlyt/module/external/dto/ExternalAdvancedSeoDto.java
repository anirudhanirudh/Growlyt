package com.growlyt.module.external.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * DTOs for External Site Advanced SEO Service (BE-349).
 */
public class ExternalAdvancedSeoDto {

    // ==================== Health History ====================

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HealthHistoryResponse {
        private UUID externalSiteId;
        private List<HealthSnapshot> history;
        private HealthTrend trend;
        private int totalSnapshots;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HealthSnapshot {
        private UUID id;
        private LocalDate snapshotDate;
        private Integer overallScore;
        private Integer technicalScore;
        private Integer contentScore;
        private Integer performanceScore;
        private Integer mobileScore;
        private Integer criticalIssues;
        private Integer warningIssues;
        private Integer infoIssues;
        private CoreWebVitalsSnapshot webVitals;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CoreWebVitalsSnapshot {
        private BigDecimal lcpScore;
        private BigDecimal fidScore;
        private BigDecimal clsScore;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HealthTrend {
        private Integer currentScore;
        private Integer previousScore;
        private Integer changePercent;
        private String direction; // UP, DOWN, STABLE
        private List<TrendPoint> trendLine;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TrendPoint {
        private LocalDate date;
        private Integer score;
    }

    // ==================== GSC Connection ====================

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GscConnectRequest {
        @NotBlank
        private String authorizationCode;
        private String redirectUri;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GscSelectPropertyRequest {
        @NotBlank
        private String propertyUrl;
        private String propertyType; // URL_PREFIX, DOMAIN
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GscConnectionResponse {
        private UUID id;
        private UUID externalSiteId;
        private String propertyUrl;
        private String propertyType;
        private String verificationStatus;
        private String syncStatus;
        private Instant lastSyncAt;
        private Instant createdAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GscPropertiesResponse {
        private List<GscProperty> properties;
        private String oauthUrl;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GscProperty {
        private String propertyUrl;
        private String propertyType;
        private String permissionLevel;
    }

    // ==================== GA4 Connection ====================

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Ga4ConnectRequest {
        @NotBlank
        private String authorizationCode;
        private String redirectUri;
        @NotBlank
        private String propertyId;
        private String propertyName;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Ga4ConnectionResponse {
        private UUID id;
        private UUID externalSiteId;
        private String propertyId;
        private String propertyName;
        private String syncStatus;
        private Instant lastSyncAt;
        private Instant createdAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Ga4TrafficResponse {
        private UUID externalSiteId;
        private LocalDate startDate;
        private LocalDate endDate;
        private TrafficSummary summary;
        private List<DailyTraffic> dailyData;
        private List<TopPage> topPages;
        private List<TrafficSource> sources;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TrafficSummary {
        private Integer sessions;
        private Integer users;
        private Integer pageViews;
        private BigDecimal bounceRate;
        private Integer avgSessionDuration;
        private BigDecimal sessionsChange;
        private BigDecimal usersChange;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DailyTraffic {
        private LocalDate date;
        private Integer sessions;
        private Integer users;
        private Integer pageViews;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TopPage {
        private String pagePath;
        private String pageTitle;
        private Integer pageViews;
        private BigDecimal avgTimeOnPage;
        private BigDecimal bounceRate;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TrafficSource {
        private String source;
        private String medium;
        private Integer sessions;
        private BigDecimal percentage;
    }

    // ==================== Index Status ====================

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class IndexStatusResponse {
        private UUID externalSiteId;
        private IndexSummary summary;
        private List<PageIndexStatus> pages;
        private Instant lastCheckedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class IndexSummary {
        private long totalPages;
        private long indexedPages;
        private long notIndexedPages;
        private long blockedPages;
        private BigDecimal indexationRate;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PageIndexStatus {
        private UUID id;
        private String pageUrl;
        private String coverageState;
        private String indexingState;
        private String pageFetchState;
        private String robotsTxtState;
        private boolean isIndexed;
        private boolean isBlocked;
        private Instant lastCheckedAt;
        private Instant lastCrawledAt;
        private Instant indexingRequestedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RequestIndexingRequest {
        @NotNull
        private List<String> urls;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RequestIndexingResponse {
        private int requestedCount;
        private int successCount;
        private int failedCount;
        private List<IndexingRequestResult> results;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class IndexingRequestResult {
        private String url;
        private boolean success;
        private String message;
    }

    // ==================== Core Web Vitals ====================

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CoreWebVitalsResponse {
        private UUID externalSiteId;
        private String url;
        private FieldData fieldData;
        private LabData labData;
        private String overallRating; // GOOD, NEEDS_IMPROVEMENT, POOR
        private Instant measuredAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FieldData {
        private MetricData lcp; // Largest Contentful Paint
        private MetricData fid; // First Input Delay
        private MetricData cls; // Cumulative Layout Shift
        private MetricData inp; // Interaction to Next Paint
        private MetricData fcp; // First Contentful Paint
        private MetricData ttfb; // Time to First Byte
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LabData {
        private BigDecimal performanceScore;
        private BigDecimal accessibilityScore;
        private BigDecimal bestPracticesScore;
        private BigDecimal seoScore;
        private Map<String, Object> audits;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MetricData {
        private BigDecimal value;
        private String unit;
        private String rating; // GOOD, NEEDS_IMPROVEMENT, POOR
        private BigDecimal percentile75;
    }
}
