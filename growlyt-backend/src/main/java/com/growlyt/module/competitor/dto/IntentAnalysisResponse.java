package com.growlyt.module.competitor.dto;

import com.growlyt.module.competitor.entity.ContentFormat;
import com.growlyt.module.competitor.entity.SearchIntent;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for search intent and content format analysis.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IntentAnalysisResponse {

    private UUID competitorId;
    private String competitorName;

    // Intent distribution
    private Map<SearchIntent, Integer> intentDistribution;
    private SearchIntent dominantIntent;
    private double dominantIntentPercentage;

    // Content format distribution
    private Map<ContentFormat, Integer> formatDistribution;
    private ContentFormat dominantFormat;
    private double dominantFormatPercentage;

    // Winning patterns
    private List<WinningPatternInfo> topWinningPatterns;

    // Summary
    private int totalContentAnalyzed;

    private Instant analyzedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WinningPatternInfo {
        private String pattern;
        private int occurrences;
        private double percentage;
        private String description;
    }
}
