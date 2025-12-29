package com.growlyt.module.integration.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Response DTO for Integration Catalog.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Integration catalog response")
public class IntegrationCatalogResponse {

    @Schema(description = "Integration categories")
    private List<IntegrationCategory> categories;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Integration category")
    public static class IntegrationCategory {
        @Schema(description = "Category name")
        private String name;

        @Schema(description = "Category key")
        private String key;

        @Schema(description = "Available integrations in this category")
        private List<IntegrationInfo> integrations;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Integration info")
    public static class IntegrationInfo {
        @Schema(description = "Provider key")
        private String provider;

        @Schema(description = "Display name")
        private String name;

        @Schema(description = "Description")
        private String description;

        @Schema(description = "Logo URL")
        private String logo;

        @Schema(description = "Features list")
        private List<String> features;

        @Schema(description = "Authentication type (oauth2, api_key)")
        private String authType;

        @Schema(description = "Whether currently connected")
        private boolean isConnected;

        @Schema(description = "Whether premium feature")
        private boolean isPremium;
    }
}
