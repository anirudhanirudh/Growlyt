package com.growlyt.module.competitor.dto;

import com.growlyt.module.competitor.entity.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for competitor data.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Competitor response")
public class CompetitorResponse {

    @Schema(description = "Competitor ID")
    private UUID id;

    @Schema(description = "Competitor name")
    private String name;

    @Schema(description = "Competitor domain")
    private String domain;

    @Schema(description = "Competitor logo URL")
    private String logoUrl;

    @Schema(description = "Description/notes")
    private String description;

    @Schema(description = "Industry")
    private String industry;

    @Schema(description = "Estimated company size")
    private CompanySizeEstimate estimatedSize;

    @Schema(description = "Is primary competitor")
    private Boolean isPrimary;

    @Schema(description = "Tracking status")
    private CompetitorStatus status;

    @Schema(description = "When tracking started")
    private Instant trackingStartedAt;

    @Schema(description = "Last analysis timestamp")
    private Instant lastAnalyzedAt;

    @Schema(description = "Next scheduled analysis")
    private Instant nextAnalysisAt;

    @Schema(description = "Additional metadata")
    private Map<String, Object> metadata;

    @Schema(description = "Created timestamp")
    private Instant createdAt;

    @Schema(description = "Updated timestamp")
    private Instant updatedAt;

    // Metrics summary (populated when available)
    @Schema(description = "Latest metrics summary")
    private MetricsSummary metrics;

    // Crawl status (populated when available)
    @Schema(description = "Current crawl/analysis status")
    private CrawlStatusInfo crawlStatus;

    /**
     * Embedded metrics summary.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MetricsSummary {
        private Long estimatedMonthlyTraffic;
        private String trafficTrend;
        private Integer domainAuthority;
        private Integer totalKeywords;
        private Integer top10Keywords;
        private Long totalBacklinks;
        private Integer contentCount;
    }

    /**
     * Embedded crawl status info for UI display.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CrawlStatusInfo {
        @Schema(description = "Crawl status: PENDING, DISCOVERING, CRAWLING, ANALYZING, COMPLETED, FAILED, NEVER_CRAWLED")
        private String status;

        @Schema(description = "User-friendly status message")
        private String statusMessage;

        @Schema(description = "Number of URLs discovered")
        private Integer urlsDiscovered;

        @Schema(description = "Number of URLs crawled")
        private Integer urlsCrawled;

        @Schema(description = "Number of content items created")
        private Integer contentItemsCreated;

        @Schema(description = "Progress percentage (0-100)")
        private Integer progressPercent;

        @Schema(description = "Is crawl/analysis currently in progress")
        private Boolean isInProgress;

        @Schema(description = "When the last crawl started")
        private Instant startedAt;

        @Schema(description = "When the last crawl completed")
        private Instant completedAt;

        @Schema(description = "Error message if failed")
        private String errorMessage;
    }

    /**
     * Create from entity.
     */
    public static CompetitorResponse fromEntity(Competitor competitor) {
        return CompetitorResponse.builder()
                .id(competitor.getId())
                .name(competitor.getName())
                .domain(competitor.getDomain())
                .logoUrl(competitor.getLogoUrl())
                .description(competitor.getDescription())
                .industry(competitor.getIndustry())
                .estimatedSize(competitor.getEstimatedSize())
                .isPrimary(competitor.getIsPrimary())
                .status(competitor.getStatus())
                .trackingStartedAt(competitor.getTrackingStartedAt())
                .lastAnalyzedAt(competitor.getLastAnalyzedAt())
                .nextAnalysisAt(competitor.getNextAnalysisAt())
                .metadata(competitor.getMetadata())
                .createdAt(competitor.getCreatedAt())
                .updatedAt(competitor.getUpdatedAt())
                .build();
    }

    /**
     * Create from entity with metrics.
     */
    public static CompetitorResponse fromEntity(Competitor competitor, CompetitorMetrics metrics) {
        CompetitorResponse response = fromEntity(competitor);
        if (metrics != null) {
            response.setMetrics(MetricsSummary.builder()
                    .estimatedMonthlyTraffic(metrics.getEstimatedMonthlyTraffic())
                    .trafficTrend(metrics.getTrafficTrend())
                    .domainAuthority(metrics.getDomainAuthority())
                    .totalKeywords(metrics.getTotalKeywords())
                    .top10Keywords(metrics.getTop10Keywords())
                    .totalBacklinks(metrics.getTotalBacklinks())
                    .contentCount(metrics.getContentCount())
                    .build());
        }
        return response;
    }

    /**
     * Create from entity with metrics and crawl job.
     */
    public static CompetitorResponse fromEntity(Competitor competitor, CompetitorMetrics metrics, CompetitorCrawlJob crawlJob) {
        CompetitorResponse response = fromEntity(competitor, metrics);
        response.setCrawlStatus(createCrawlStatusInfo(crawlJob));
        return response;
    }

    /**
     * Create CrawlStatusInfo from a CompetitorCrawlJob.
     */
    public static CrawlStatusInfo createCrawlStatusInfo(CompetitorCrawlJob job) {
        if (job == null) {
            return CrawlStatusInfo.builder()
                    .status("NEVER_CRAWLED")
                    .statusMessage("Analysis not started yet")
                    .isInProgress(false)
                    .progressPercent(0)
                    .build();
        }

        String statusMessage = switch (job.getStatus()) {
            case PENDING -> "Waiting to start analysis...";
            case DISCOVERING -> "Discovering competitor pages...";
            case CRAWLING -> "Analyzing competitor content...";
            case ANALYZING -> "Processing analysis results...";
            case COMPLETED -> "Analysis complete";
            case FAILED -> "Analysis failed";
            case CANCELLED -> "Analysis cancelled";
        };

        // Calculate progress percentage
        int progressPercent = 0;
        if (job.getUrlsDiscovered() != null && job.getUrlsDiscovered() > 0 && job.getUrlsCrawled() != null) {
            progressPercent = Math.min(100, (job.getUrlsCrawled() * 100) / job.getUrlsDiscovered());
        }
        if (job.getStatus() == CrawlJobStatus.COMPLETED) {
            progressPercent = 100;
        }

        boolean isInProgress = job.getStatus() == CrawlJobStatus.PENDING ||
                job.getStatus() == CrawlJobStatus.DISCOVERING ||
                job.getStatus() == CrawlJobStatus.CRAWLING ||
                job.getStatus() == CrawlJobStatus.ANALYZING;

        return CrawlStatusInfo.builder()
                .status(job.getStatus().name())
                .statusMessage(statusMessage)
                .urlsDiscovered(job.getUrlsDiscovered())
                .urlsCrawled(job.getUrlsCrawled())
                .contentItemsCreated(job.getContentItemsCreated())
                .progressPercent(progressPercent)
                .isInProgress(isInProgress)
                .startedAt(job.getStartedAt())
                .completedAt(job.getCompletedAt())
                .errorMessage(job.getStatus() == CrawlJobStatus.FAILED ?
                        (job.getErrors() != null && !job.getErrors().isEmpty() ?
                                job.getErrors().get(job.getErrors().size() - 1).toString() : "Unknown error") : null)
                .build();
    }
}
