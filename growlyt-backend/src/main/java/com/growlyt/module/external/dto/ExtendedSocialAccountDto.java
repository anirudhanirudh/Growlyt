package com.growlyt.module.external.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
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
 * DTOs for Extended Social Accounts (YouTube, TikTok, Pinterest, Threads).
 */
public class ExtendedSocialAccountDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ConnectRequest {
        @NotBlank(message = "Redirect URL is required")
        private String redirectUrl;

        private List<String> scopes;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OAuthCallbackRequest {
        private String code;
        private String state;
        private String error;
        private String errorDescription;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Response {
        private UUID id;
        private String platform;
        private String platformUserId;
        private String accountName;
        private String accountHandle;
        private String profileImageUrl;
        private Boolean isActive;
        private Boolean isVerified;
        private Instant lastVerifiedAt;
        private String errorMessage;
        private Integer followerCount;
        private Integer followingCount;
        private Integer postCount;
        private Instant statsUpdatedAt;
        private Instant connectedAt;
        private List<String> scopes;
        private PlatformCapabilities capabilities;
        private PlatformSpecificData platformData;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PlatformCapabilities {
        // YouTube
        private Boolean canUploadVideo;
        private Boolean canPostCommunity;
        private Boolean canReadAnalytics;
        private Boolean canManagePlaylists;

        // TikTok
        private Boolean canPostVideo;
        private Boolean canReadComments;
        private Boolean canAccessSounds;

        // Pinterest
        private Boolean canCreatePins;
        private Boolean canCreateIdeaPins;
        private Boolean canManageBoards;
        private Boolean canAccessRichPins;

        // Threads
        private Boolean canPostText;
        private Boolean canPostImages;
        private Boolean canQuotePost;
        private Boolean canReadReplies;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PlatformSpecificData {
        // YouTube
        private String youtubeChannelId;
        private String youtubeUploadPlaylistId;
        private Long youtubeSubscriberCount;
        private Long youtubeVideoCount;
        private Long youtubeViewCount;

        // TikTok
        private String tiktokOpenId;
        private Long tiktokVideoCount;
        private Long tiktokLikeCount;

        // Pinterest
        private List<String> pinterestBoardIds;
        private List<PinterestBoard> pinterestBoards;
        private Long pinterestPinCount;
        private Long pinterestMonthlyViews;

        // Threads
        private Long threadsFollowerCount;
        private Long threadsPostCount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PinterestBoard {
        private String id;
        private String name;
        private String description;
        private String imageUrl;
        private Integer pinCount;
        private Boolean isSecret;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AuthorizationUrl {
        private String authUrl;
        private String state;
        private String platform;
        private Instant expiresAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RefreshStatsResponse {
        private UUID accountId;
        private String platform;
        private Integer followerCount;
        private Integer followingCount;
        private Integer postCount;
        private Instant updatedAt;
        private Map<String, Object> additionalStats;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AccountsSummary {
        private Integer totalAccounts;
        private Integer activeAccounts;
        private Integer needsAttention;
        private Long totalFollowers;
        private Map<String, Integer> byPlatform;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DisconnectResponse {
        private UUID accountId;
        private String platform;
        private String accountName;
        private Boolean disconnected;
        private Instant disconnectedAt;

        public boolean isDisconnected() {
            return disconnected != null && disconnected;
        }
    }

    /**
     * Platform information for supported social platforms.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PlatformInfo {
        private String platform;
        private String displayName;
        private String authType;
        private List<String> defaultScopes;
        private String capabilities;
    }

    /**
     * Response for token refresh operations.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TokenRefreshResponse {
        private UUID accountId;
        private String platform;
        private Boolean success;
        private Instant expiresAt;
        private String message;

        public boolean isSuccess() {
            return success != null && success;
        }
    }

    /**
     * Response for account verification operations.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VerificationResponse {
        private UUID accountId;
        private String platform;
        private Boolean isValid;
        private String message;
        private Instant verifiedAt;
        private PlatformCapabilities capabilities;

        public boolean isValid() {
            return isValid != null && isValid;
        }
    }
}
