package com.growlyt.module.competitor.dto;

import com.growlyt.module.competitor.entity.MarketPositionSummary;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Response DTO for market position.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Market position response")
public class MarketPositionResponse {

    @Schema(description = "Summary date")
    private LocalDate summaryDate;

    // Share of Voice
    @Schema(description = "Share of voice percentage")
    private BigDecimal shareOfVoicePercent;

    @Schema(description = "Keywords contributing to share of voice")
    private Integer shareOfVoiceKeywords;

    @Schema(description = "Our rank by share of voice")
    private Integer shareOfVoiceRank;

    // Content Velocity
    @Schema(description = "Our posts per week")
    private BigDecimal ourPostsPerWeek;

    @Schema(description = "Average competitor posts per week")
    private BigDecimal avgCompetitorPostsPerWeek;

    @Schema(description = "Our rank by content velocity")
    private Integer contentVelocityRank;

    @Schema(description = "Content velocity status (above_average, average, below_average)")
    private String contentVelocityStatus;

    // Authority
    @Schema(description = "Our domain authority")
    private Integer ourAuthority;

    @Schema(description = "Industry average authority")
    private BigDecimal industryAvgAuthority;

    @Schema(description = "Our rank by authority")
    private Integer authorityRank;

    // Traffic
    @Schema(description = "Our estimated traffic")
    private Long ourTraffic;

    @Schema(description = "Total market traffic")
    private Long totalMarketTraffic;

    @Schema(description = "Traffic share percentage")
    private BigDecimal trafficSharePercent;

    @Schema(description = "Our rank by traffic")
    private Integer trafficRank;

    // Overall
    @Schema(description = "Overall market rank")
    private Integer overallMarketRank;

    @Schema(description = "Number of tracked competitors")
    private Integer competitorCount;

    @Schema(description = "Is market leader")
    private Boolean isMarketLeader;

    @Schema(description = "Competitor rankings")
    private List<Map<String, Object>> competitorRankings;

    /**
     * Create from entity.
     */
    public static MarketPositionResponse fromEntity(MarketPositionSummary summary) {
        return MarketPositionResponse.builder()
                .summaryDate(summary.getSummaryDate())
                .shareOfVoicePercent(summary.getShareOfVoicePercent())
                .shareOfVoiceKeywords(summary.getShareOfVoiceKeywords())
                .shareOfVoiceRank(summary.getShareOfVoiceRank())
                .ourPostsPerWeek(summary.getOurPostsPerWeek())
                .avgCompetitorPostsPerWeek(summary.getAvgCompetitorPostsPerWeek())
                .contentVelocityRank(summary.getContentVelocityRank())
                .contentVelocityStatus(summary.getContentVelocityStatus())
                .ourAuthority(summary.getOurAuthority())
                .industryAvgAuthority(summary.getIndustryAvgAuthority())
                .authorityRank(summary.getAuthorityRank())
                .ourTraffic(summary.getOurTraffic())
                .totalMarketTraffic(summary.getTotalMarketTraffic())
                .trafficSharePercent(summary.getTrafficSharePercent())
                .trafficRank(summary.getTrafficRank())
                .overallMarketRank(summary.getOverallMarketRank())
                .competitorCount(summary.getCompetitorCount())
                .isMarketLeader(summary.isMarketLeader())
                .competitorRankings(summary.getCompetitorRankings())
                .build();
    }
}
