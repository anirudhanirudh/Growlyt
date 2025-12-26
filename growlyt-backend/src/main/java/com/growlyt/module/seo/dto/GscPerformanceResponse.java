package com.growlyt.module.seo.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class GscPerformanceResponse {
    private Long totalClicks;
    private Long totalImpressions;
    private BigDecimal averageCtr;
    private BigDecimal averagePosition;

    private List<DailyMetrics> dailyTrend;
    private List<QueryMetrics> topQueries;
    private List<PageMetrics> topPages;
    private List<CountryMetrics> byCountry;
    private List<DeviceMetrics> byDevice;

    @Data
    @Builder
    public static class DailyMetrics {
        private LocalDate date;
        private Long clicks;
        private Long impressions;
        private BigDecimal position;
    }

    @Data
    @Builder
    public static class QueryMetrics {
        private String query;
        private Long clicks;
        private Long impressions;
        private BigDecimal ctr;
        private BigDecimal position;
    }

    @Data
    @Builder
    public static class PageMetrics {
        private String page;
        private Long clicks;
        private Long impressions;
        private BigDecimal ctr;
        private BigDecimal position;
    }

    @Data
    @Builder
    public static class CountryMetrics {
        private String country;
        private Long clicks;
        private Long impressions;
    }

    @Data
    @Builder
    public static class DeviceMetrics {
        private String device;
        private Long clicks;
        private Long impressions;
    }
}
