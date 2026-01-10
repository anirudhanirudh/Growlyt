package com.growlyt.module.external.dto;

import com.growlyt.module.external.entity.CmsAuthType;
import com.growlyt.module.external.entity.ExternalSiteType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * DTOs for CMS Connection API operations.
 */
public class CmsConnectionDto {

    /**
     * Generic connect request for initiating OAuth connection.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Request to initiate CMS connection")
    public static class ConnectRequest {

        @Schema(description = "OAuth redirect URL")
        private String redirectUrl;

        @Schema(description = "Requested OAuth scopes")
        private List<String> scopes;
    }

    /**
     * Response DTO for OAuth initiation.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "OAuth initiation response")
    public static class OAuthInitiateResponse {

        @Schema(description = "Authorization URL to redirect user to")
        private String authorizationUrl;

        @Schema(description = "State parameter for CSRF protection")
        private String state;

        @Schema(description = "Expiry time for the state (seconds)")
        private Integer expiresIn;
    }

    /**
     * Response DTO for CMS connection operations.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "CMS connection response")
    public static class ConnectionResponse {

        @Schema(description = "Connection ID")
        private UUID id;

        @Schema(description = "External site ID")
        private UUID externalSiteId;

        @Schema(description = "CMS type")
        private String cmsType;

        @Schema(description = "Authentication type")
        private String authType;

        @Schema(description = "Connection status")
        private String status;

        @Schema(description = "Last verification timestamp")
        private Instant lastVerifiedAt;

        @Schema(description = "Error message if any")
        private String errorMessage;

        @Schema(description = "CMS capabilities")
        private Capabilities capabilities;

        @Schema(description = "Sync settings")
        private SyncSettings syncSettings;

        @Schema(description = "Connection creation timestamp")
        private Instant createdAt;
    }

    /**
     * Request DTO for connecting via Application Password (WordPress).
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Request to connect via Application Password")
    public static class ApplicationPasswordConnectRequest {

        @NotNull(message = "CMS type is required")
        @Schema(description = "CMS type", example = "WORDPRESS")
        private ExternalSiteType cmsType;

        @NotBlank(message = "Username is required")
        @Schema(description = "WordPress username", example = "admin")
        private String username;

        @NotBlank(message = "Application password is required")
        @Schema(description = "WordPress Application Password", example = "xxxx xxxx xxxx xxxx xxxx xxxx")
        private String applicationPassword;

        @Schema(description = "API base URL (defaults to site URL + /wp-json/wp/v2)")
        private String apiBaseUrl;
    }

    /**
     * Request DTO for connecting via API Key.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Request to connect via API Key")
    public static class ApiKeyConnectRequest {

        @NotNull(message = "CMS type is required")
        @Schema(description = "CMS type", example = "GHOST")
        private ExternalSiteType cmsType;

        @NotBlank(message = "API key is required")
        @Schema(description = "API key", example = "abc123def456")
        private String apiKey;

        @Schema(description = "API secret (if required)")
        private String apiSecret;

        @Schema(description = "API base URL")
        private String apiBaseUrl;

        @Schema(description = "Username (for Application Password auth)")
        private String username;
    }

    /**
     * Request DTO for initiating OAuth connection.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Request to initiate OAuth connection")
    public static class OAuthInitRequest {

        @NotNull(message = "CMS type is required")
        @Schema(description = "CMS type", example = "WIX")
        private ExternalSiteType cmsType;

        @Schema(description = "Redirect URL after OAuth", example = "https://app.growlyt.site/oauth/callback/wix")
        private String redirectUrl;
    }

    /**
     * Response DTO for OAuth initiation.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "OAuth initiation response")
    public static class OAuthInitResponse {

        @Schema(description = "Authorization URL to redirect user to")
        private String authorizationUrl;

        @Schema(description = "State parameter for CSRF protection")
        private String state;

        @Schema(description = "Expiry time for the state (seconds)")
        private Integer expiresIn;
    }

    /**
     * Request DTO for OAuth callback.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "OAuth callback request")
    public static class OAuthCallbackRequest {

        @NotBlank(message = "Authorization code is required")
        @Schema(description = "Authorization code from OAuth provider")
        private String code;

        @NotBlank(message = "State is required")
        @Schema(description = "State parameter for verification")
        private String state;
    }

    /**
     * Request DTO for updating connection settings.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Request to update connection settings")
    public static class UpdateSettingsRequest {

        @Schema(description = "Sync blog posts")
        private Boolean syncPosts;

        @Schema(description = "Sync pages")
        private Boolean syncPages;

        @Schema(description = "Sync media files")
        private Boolean syncMedia;

        @Schema(description = "Sync categories/tags")
        private Boolean syncCategories;

        @Schema(description = "Enable auto-publish")
        private Boolean autoPublish;
    }

    /**
     * Response DTO for CMS connection details.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "CMS connection details")
    public static class Response {

        @Schema(description = "Connection ID")
        private UUID id;

        @Schema(description = "External site ID")
        private UUID externalSiteId;

        @Schema(description = "External site name")
        private String siteName;

        @Schema(description = "External site URL")
        private String siteUrl;

        @Schema(description = "CMS type")
        private String cmsType;

        @Schema(description = "Authentication type")
        private String authType;

        @Schema(description = "Connection status")
        private String status;

        @Schema(description = "API base URL")
        private String apiBaseUrl;

        @Schema(description = "API version")
        private String apiVersion;

        @Schema(description = "Last verification timestamp")
        private Instant lastVerifiedAt;

        @Schema(description = "Error message if any")
        private String errorMessage;

        @Schema(description = "CMS capabilities")
        private Capabilities capabilities;

        @Schema(description = "Sync settings")
        private SyncSettings syncSettings;

        @Schema(description = "Connection creation timestamp")
        private Instant createdAt;

        @Schema(description = "Last update timestamp")
        private Instant updatedAt;
    }

    /**
     * CMS capabilities sub-DTO.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "CMS capabilities")
    public static class Capabilities {

        @Schema(description = "Can publish blog posts")
        private Boolean canPublishPosts;

        @Schema(description = "Can publish pages")
        private Boolean canPublishPages;

        @Schema(description = "Can upload media")
        private Boolean canUploadMedia;

        @Schema(description = "Can manage categories")
        private Boolean canManageCategories;

        @Schema(description = "Can manage tags")
        private Boolean canManageTags;

        @Schema(description = "Can schedule posts")
        private Boolean canSchedulePosts;
    }

    /**
     * Sync settings sub-DTO.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Sync settings")
    public static class SyncSettings {

        @Schema(description = "Sync blog posts")
        private Boolean syncPosts;

        @Schema(description = "Sync pages")
        private Boolean syncPages;

        @Schema(description = "Sync media files")
        private Boolean syncMedia;

        @Schema(description = "Sync categories/tags")
        private Boolean syncCategories;

        @Schema(description = "Auto-publish enabled")
        private Boolean autoPublish;
    }

    /**
     * Connection verification response.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Connection verification result")
    public static class VerificationResponse {

        @Schema(description = "Whether connection is valid")
        private Boolean valid;

        @Schema(description = "Connection status")
        private String status;

        @Schema(description = "Verification message")
        private String message;

        @Schema(description = "CMS capabilities")
        private Capabilities capabilities;

        @Schema(description = "Last verified timestamp")
        private Instant lastVerifiedAt;

        public boolean isValid() {
            return valid != null && valid;
        }
    }

    /**
     * Token refresh response.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Token refresh result")
    public static class TokenRefreshResponse {

        @Schema(description = "Whether refresh was successful")
        private Boolean success;

        @Schema(description = "New token expiry timestamp")
        private Instant newExpiresAt;

        @Schema(description = "Error message if failed")
        private String errorMessage;
    }

    /**
     * Summary DTO for CMS connections dashboard.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "CMS connections summary")
    public static class Summary {

        @Schema(description = "Total connections")
        private Integer totalConnections;

        @Schema(description = "Connected (active) connections")
        private Integer connectedCount;

        @Schema(description = "Connections needing attention")
        private Integer needsAttentionCount;

        @Schema(description = "Connections by CMS type")
        private Map<String, Integer> byCmsType;

        @Schema(description = "Connections list")
        private List<Response> connections;
    }
}
