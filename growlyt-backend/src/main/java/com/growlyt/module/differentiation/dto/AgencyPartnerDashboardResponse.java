package com.growlyt.module.differentiation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Response DTO for agency partner dashboard.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgencyPartnerDashboardResponse {

    private AgencyPartnerResponse partner;
    private DashboardStats stats;
    private List<AgencyPartnerClientResponse> recentClients;
    private List<AgencyPartnerCommissionResponse> recentCommissions;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DashboardStats {
        private Integer totalClients;
        private Integer activeClients;
        private BigDecimal monthlyRecurringRevenue;
        private BigDecimal pendingCommission;
        private BigDecimal totalEarned;
        private BigDecimal monthOverMonthGrowth;
        private Integer clientsAtCapacity;
        private Integer maxClients;
    }
}
