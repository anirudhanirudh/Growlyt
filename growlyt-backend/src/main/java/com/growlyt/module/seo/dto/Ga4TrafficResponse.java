package com.growlyt.module.seo.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
public class Ga4TrafficResponse {
    private Long totalSessions;
    private Long totalUsers;
    private Long totalNewUsers;
    private Long totalPageviews;
    private BigDecimal avgSessionDuration;
    private BigDecimal bounceRate;
    private BigDecimal pagesPerSession;

    private List<DailyMetrics> dailyTrend;
    private List<SourceMetrics> bySource;
    private List<PageMetrics> topPages;
    private List<CountryMetrics> byCountry;
    private List<DeviceMetrics> byDevice;

    @Data
    @Builder
    public static class DailyMetrics {
        private LocalDate date;
        private Long sessions;
        private Long users;
        private Long pageviews;
    }

    @Data
    @Builder
    public static class SourceMetrics {
        private String source;
        private String medium;
        private Long sessions;
        private Long users;
    }

    @Data
    @Builder
    public static class PageMetrics {
        private String pagePath;
        private Long pageviews;
        private BigDecimal avgSessionDuration;
        private BigDecimal bounceRate;
    }

    @Data
    @Builder
    public static class CountryMetrics {
        private String country;
        private Long sessions;
        private Long users;
    }

    @Data
    @Builder
    public static class DeviceMetrics {
        private String device;
        private Long sessions;
        private Long users;
    }
}
