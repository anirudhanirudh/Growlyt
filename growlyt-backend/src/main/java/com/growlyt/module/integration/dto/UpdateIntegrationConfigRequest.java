package com.growlyt.module.integration.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Request DTO for updating integration configuration.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Update integration config request")
public class UpdateIntegrationConfigRequest {

    @Schema(description = "Sync configuration")
    private SyncConfig syncConfig;

    @Schema(description = "Integration-specific configuration")
    private Map<String, Object> config;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Sync configuration")
    public static class SyncConfig {
        @Schema(description = "Sync leads/contacts")
        private Boolean syncLeads;

        @Schema(description = "Sync companies")
        private Boolean syncCompanies;

        @Schema(description = "Sync deals/opportunities")
        private Boolean syncDeals;

        @Schema(description = "Sync activities")
        private Boolean syncActivities;

        @Schema(description = "Sync direction (inbound, outbound, bidirectional)")
        private String syncDirection;

        @Schema(description = "Sync frequency (hourly, daily, weekly)")
        private String syncFrequency;

        @Schema(description = "Field mapping configuration")
        private Map<String, String> fieldMapping;
    }
}
