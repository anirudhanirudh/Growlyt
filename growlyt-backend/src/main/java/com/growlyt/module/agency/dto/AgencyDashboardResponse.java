package com.growlyt.module.agency.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for agency dashboard.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgencyDashboardResponse {

    private AgencyInfo agency;
    private SummaryStats summary;
    private MetricsStats metrics;
    private BillingStats billing;
    private List<ClientSummary> clients;
    private List<AlertItem> alerts;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AgencyInfo {
        private UUID id;
        private String name;
        private String slug;
        private Integer maxClients;
        private Integer currentClients;
        private Boolean isVerified;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SummaryStats {
        private Integer totalClients;
        private Integer activeClients;
        private Integer pausedClients;
        private Integer churnedClients;
        private Integer totalSeats;
        private Integer usedSeats;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MetricsStats {
        private Long totalTraffic;
        private Long totalLeads;
        private Long totalKeywords;
        private Integer avgHealthScore;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BillingStats {
        private BillingPeriod currentMonth;
        private BillingPeriod lastMonth;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BillingPeriod {
        private BigDecimal wholesaleAmount;
        private BigDecimal retailAmount;
        private BigDecimal marginAmount;
        private BigDecimal marginPercent;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ClientSummary {
        private UUID id;
        private String name;
        private String status;
        private String plan;
        private Long traffic;
        private Long leads;
        private Integer healthScore;
        private Instant lastActivity;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AlertItem {
        private String type; // info, warning, error
        private UUID clientId;
        private String clientName;
        private String message;
        private Instant createdAt;
    }
}
