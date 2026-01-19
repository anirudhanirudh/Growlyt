package com.growlyt.module.video.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class ProviderUsageResponse {
    private String period;
    private Integer totalVideosGenerated;
    private BigDecimal totalMinutesGenerated;
    private BigDecimal totalCost;

    private List<ProviderUsage> byProvider;
    private List<String> recommendations;

    @Data
    @Builder
    public static class ProviderUsage {
        private String providerCode;
        private String providerName;
        private Integer videos;
        private BigDecimal minutes;
        private BigDecimal cost;
        private Integer avgQualityScore;
        private BigDecimal failureRate;
    }
}
