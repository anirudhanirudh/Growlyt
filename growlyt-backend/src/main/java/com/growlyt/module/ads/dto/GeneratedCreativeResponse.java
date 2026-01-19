package com.growlyt.module.ads.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
public class GeneratedCreativeResponse {
    private String creativeType;

    // Generated copy (for AD_COPY)
    private List<GeneratedCopy> headlines;
    private List<GeneratedCopy> descriptions;
    private List<GeneratedCopy> primaryTexts;

    // Generated image (for AD_IMAGE)
    private String imageUrl;
    private String thumbnailUrl;
    private String aspectRatio;
    private Integer width;
    private Integer height;

    // Provider info
    private String providerCode;
    private String providerName;
    private String modelUsed;

    // Generation details
    private String prompt;
    private Long generationTimeMs;
    private Map<String, Object> metadata;

    @Data
    @Builder
    public static class GeneratedCopy {
        private String text;
        private Integer characterCount;
        private Double score;
        private String variant;
    }
}
