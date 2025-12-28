package com.growlyt.module.distribution.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * DTOs for Email Integration operations.
 */
public class EmailIntegrationDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Email integration response")
    public static class Response {
        private UUID id;
        private String platform;
        private String platformLabel;
        private String platformIcon;
        private String accountId;
        private String accountName;
        private Boolean isActive;
        private String syncStatus;
        private String syncError;
        private Instant lastSyncAt;
        private List<MailingList> lists;
        private String defaultListId;
        private int totalSubscribers;
        private Instant createdAt;
        private Instant updatedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Mailing list info")
    public static class MailingList {
        private String id;
        private String name;
        private int memberCount;
        private boolean isDefault;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Connect email platform request")
    public static class ConnectRequest {
        @NotBlank(message = "Platform is required")
        @Schema(description = "Platform: mailchimp, convertkit, activecampaign, klaviyo")
        private String platform;

        @NotBlank(message = "API key is required")
        private String apiKey;

        private String apiSecret; // for platforms that need it
        private String serverPrefix; // for Mailchimp
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Update email integration request")
    public static class UpdateRequest {
        private String defaultListId;
        private Boolean isActive;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Sync lists request")
    public static class SyncRequest {
        private boolean forceRefresh;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Platform info")
    public static class PlatformInfo {
        private String platform;
        private String label;
        private String description;
        private String logoUrl;
        private boolean requiresApiSecret;
        private boolean requiresServerPrefix;
        private List<String> features;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Integration summary")
    public static class IntegrationSummary {
        private int connectedPlatforms;
        private int totalLists;
        private int totalSubscribers;
        private List<Response> integrations;
        private List<PlatformInfo> availablePlatforms;
    }
}
