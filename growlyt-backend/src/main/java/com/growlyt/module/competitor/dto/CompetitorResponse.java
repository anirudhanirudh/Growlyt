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
}
