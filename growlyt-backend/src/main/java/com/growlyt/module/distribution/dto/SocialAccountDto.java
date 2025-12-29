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
 * DTOs for Social Account operations.
 */
public class SocialAccountDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Social account response")
    public static class Response {
        private UUID id;
        private String platform;
        private String accountType;
        private String accountId;
        private String accountName;
        private String accountHandle;
        private String profileImageUrl;
        private Boolean isActive;
        private Boolean needsReconnect;
        private Instant tokenExpiresAt;
        private Instant lastSyncAt;
        private Integer followerCount;
        private List<String> scopes;
        private Instant createdAt;
        private Instant updatedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "OAuth callback request")
    public static class OAuthCallbackRequest {
        @NotBlank(message = "Platform is required")
        @Schema(description = "Platform: linkedin, twitter, facebook, instagram")
        private String platform;

        @NotBlank(message = "Authorization code is required")
        private String code;

        private String state;
        private String redirectUri;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "OAuth initiate response")
    public static class OAuthInitiateResponse {
        private String authorizationUrl;
        private String state;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Token refresh response")
    public static class TokenRefreshResponse {
        private UUID accountId;
        private String platform;
        private boolean success;
        private String errorMessage;
        private Instant newExpiresAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Account health response")
    public static class AccountHealthResponse {
        private UUID accountId;
        private String platform;
        private String accountName;
        private String status; // healthy, expiring_soon, expired, error
        private Instant tokenExpiresAt;
        private Long daysUntilExpiry;
        private String lastError;
        private Instant lastSyncAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Connected accounts summary")
    public static class AccountsSummary {
        private int totalAccounts;
        private int activeAccounts;
        private int needsAttention;
        private long totalFollowers;
        private Map<String, Integer> byPlatform;
        private List<Response> accounts;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "OAuth initiation request")
    public static class OAuthInitRequest {
        @NotBlank(message = "Platform is required")
        @Schema(description = "Platform: linkedin, twitter, facebook, instagram")
        private String platform;

        private String redirectUri;
        private List<String> requestedScopes;
    }

    /**
     * Alias for OAuthInitiateResponse used by controller.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "OAuth init response")
    public static class OAuthInitResponse {
        private String authorizationUrl;
        private String state;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Update account request")
    public static class UpdateRequest {
        private Boolean isActive;
        private String accountName;
        private List<String> scopes;
    }

    /**
     * Alias for AccountHealthResponse used by controller.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Account health status")
    public static class AccountHealth {
        private UUID accountId;
        private String platform;
        private String accountName;
        private String status; // healthy, expiring_soon, expired, error
        private Instant tokenExpiresAt;
        private Long daysUntilExpiry;
        private String lastError;
        private Instant lastSyncAt;
    }
}
