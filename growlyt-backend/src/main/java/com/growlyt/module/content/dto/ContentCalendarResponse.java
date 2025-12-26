package com.growlyt.module.content.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContentCalendarResponse {
    private String month;
    private List<CalendarEntry> entries;
    private CalendarStats stats;
    private List<Recommendation> recommendations;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CalendarEntry {
        private UUID id;
        private LocalDate date;
        private LocalTime time;
        private String timezone;
        private String status;
        private Boolean autoPublish;
        private Boolean autoGenerate;
        private String notes;

        private ArticleSummary article;
        private BriefSummary brief;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ArticleSummary {
        private UUID id;
        private String title;
        private String status;
        private String contentType;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BriefSummary {
        private UUID id;
        private String title;
        private String contentType;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CalendarStats {
        private Integer scheduledThisMonth;
        private Integer publishedThisMonth;
        private Integer draftsDue;
        private Integer overdue;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Recommendation {
        private String type;
        private String message;
        private Object current;
        private Object recommended;
    }
}
