package com.growlyt.module.video.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Builder
public class PhotoAnalysisResponse {
    private Boolean isValid;
    private Integer qualityScore;

    // For lip-sync analysis
    private Boolean suitable;
    private Boolean faceDetected;
    private Integer faceCount;
    private List<String> issues;
    private List<String> recommendations;
    private PhotoRequirements photoRequirements;

    private Map<String, RequirementResult> requirements;

    private List<String> suggestions;
    private List<String> warnings;

    private Boolean canProceed;
    private String recommendedProvider;

    private String analysisDetails;

    @Data
    @Builder
    public static class RequirementResult {
        private Boolean met;
        private String message;
        private Double confidence;
    }

    @Data
    @Builder
    public static class PhotoRequirements {
        private Integer minWidth;
        private Integer minHeight;
        private String maxFileSize;
        private List<String> supportedFormats;
        private List<String> requirements;
    }
}
