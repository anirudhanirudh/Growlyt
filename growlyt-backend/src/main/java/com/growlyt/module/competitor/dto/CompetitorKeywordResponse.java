package com.growlyt.module.competitor.dto;

import com.growlyt.module.competitor.entity.CompetitorKeyword;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO for competitor keyword responses.
 */
@Data
@Builder
public class CompetitorKeywordResponse {

    private UUID id;
    private UUID competitorId;
    private String competitorName;
    private String keyword;
    private Integer searchVolume;
    private Integer keywordDifficulty;
    private Integer currentPosition;
    private Integer previousPosition;
    private Integer positionChange;
    private String positionTrend;
    private String rankingUrl;
    private Instant firstSeenAt;
    private Instant lastUpdatedAt;

    public static CompetitorKeywordResponse fromEntity(CompetitorKeyword keyword) {
        String trend = null;
        if (keyword.getPositionChange() != null) {
            if (keyword.getPositionChange() > 0) trend = "UP";
            else if (keyword.getPositionChange() < 0) trend = "DOWN";
            else trend = "STABLE";
        }

        return CompetitorKeywordResponse.builder()
                .id(keyword.getId())
                .competitorId(keyword.getCompetitor().getId())
                .competitorName(keyword.getCompetitor().getName())
                .keyword(keyword.getKeyword())
                .searchVolume(keyword.getSearchVolume())
                .keywordDifficulty(keyword.getKeywordDifficulty())
                .currentPosition(keyword.getCurrentPosition())
                .previousPosition(keyword.getPreviousPosition())
                .positionChange(keyword.getPositionChange())
                .positionTrend(trend)
                .rankingUrl(keyword.getRankingUrl())
                .firstSeenAt(keyword.getFirstSeenAt())
                .lastUpdatedAt(keyword.getLastUpdatedAt())
                .build();
    }
}
