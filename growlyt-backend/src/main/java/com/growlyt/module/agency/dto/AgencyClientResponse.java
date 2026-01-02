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
 * Response DTO for agency client.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgencyClientResponse {

    private UUID id;
    private UUID organizationId;
    private String name;
    private String slug;
    private String status;
    private String plan;
    private BigDecimal monthlyFee;
    private Integer seatsAllocated;
    private Integer seatsUsed;
    private Instant onboardedAt;
    private Instant lastActivityAt;
    private List<String> tags;
    private String notes;
    private ClientMetrics metrics;
    private String portalUrl;
    private Instant createdAt;
    private Instant updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ClientMetrics {
        private Long traffic;
        private Long leads;
        private Long keywords;
        private Integer healthScore;
    }
}
