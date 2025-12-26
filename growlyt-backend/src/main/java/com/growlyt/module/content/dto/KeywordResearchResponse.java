package com.growlyt.module.content.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KeywordResearchResponse {
    private UUID taskId;
    private String status;
    private Integer progress;
    private String currentStep;
    private Integer estimatedTimeSeconds;
    private String message;

    // Results (when completed)
    private List<KeywordResponse> keywords;
    private List<ClusterResult> clusters;
    private List<QuickWinResult> quickWins;
    private List<ContentGapResult> contentGaps;
    private Integer totalKeywordsFound;
    private Integer processingTimeMs;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ClusterResult {
        private String name;
        private List<String> keywords;
        private Integer totalVolume;
        private Integer avgDifficulty;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class QuickWinResult {
        private String keyword;
        private String reason;
        private Integer searchVolume;
        private Integer keywordDifficulty;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ContentGapResult {
        private String topic;
        private List<String> keywords;
        private String reason;
    }
}
