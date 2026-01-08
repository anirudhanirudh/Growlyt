package com.growlyt.module.external.dto;

import com.growlyt.module.external.entity.ExternalSiteType;
import com.growlyt.module.external.entity.VerificationMethod;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * DTOs for External Site API operations.
 */
public class ExternalSiteDto {

    /**
     * Request DTO for creating a new external site.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Request to register a new external site")
    public static class CreateRequest {

        @NotBlank(message = "Site name is required")
        @Size(max = 255, message = "Site name must not exceed 255 characters")
        @Schema(description = "Display name for the site", example = "My WordPress Blog")
        private String name;

        @NotBlank(message = "Site URL is required")
        @Schema(description = "URL of the external site", example = "https://myblog.com")
        private String siteUrl;

        @NotNull(message = "Site type is required")
        @Schema(description = "Type of the external site/CMS", example = "WORDPRESS")
        private ExternalSiteType siteType;

        @Schema(description = "Additional settings for the site")
        private Map<String, Object> settings;
    }

    /**
     * Request DTO for updating an external site.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Request to update an external site")
    public static class UpdateRequest {

        @Size(max = 255, message = "Site name must not exceed 255 characters")
        @Schema(description = "Display name for the site", example = "My WordPress Blog")
        private String name;

        @Schema(description = "Whether the site is active")
        private Boolean isActive;

        @Schema(description = "GA4 Property ID", example = "G-XXXXXXXXXX")
        private String ga4PropertyId;

        @Schema(description = "Google Search Console Property URL", example = "https://myblog.com")
        private String gscPropertyUrl;

        @Schema(description = "Additional settings for the site")
        private Map<String, Object> settings;
    }

    /**
     * Response DTO for external site details.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "External site details")
    public static class Response {

        @Schema(description = "Site ID")
        private UUID id;

        @Schema(description = "Organization ID")
        private UUID organizationId;

        @Schema(description = "Display name for the site")
        private String name;

        @Schema(description = "URL of the external site")
        private String siteUrl;

        @Schema(description = "Type of the external site/CMS")
        private String siteType;

        @Schema(description = "Detected CMS platform")
        private String detectedCms;

        @Schema(description = "Detected CMS version")
        private String detectedCmsVersion;

        @Schema(description = "Whether the site has SSL")
        private Boolean hasSsl;

        @Schema(description = "Whether the site is mobile-friendly")
        private Boolean isMobileFriendly;

        @Schema(description = "GA4 Property ID")
        private String ga4PropertyId;

        @Schema(description = "Google Search Console Property URL")
        private String gscPropertyUrl;

        @Schema(description = "Whether GA4 is connected")
        private Boolean ga4Connected;

        @Schema(description = "Whether GSC is connected")
        private Boolean gscConnected;

        @Schema(description = "Whether the site is active")
        private Boolean isActive;

        @Schema(description = "Whether CMS connection is established")
        private Boolean cmsConnected;

        @Schema(description = "Whether site ownership is verified")
        private Boolean isVerified;

        @Schema(description = "Last crawl timestamp")
        private Instant lastCrawlAt;

        @Schema(description = "Last publish timestamp")
        private Instant lastPublishAt;

        @Schema(description = "Verification timestamp")
        private Instant verifiedAt;

        @Schema(description = "Site settings")
        private Map<String, Object> settings;

        @Schema(description = "Creation timestamp")
        private Instant createdAt;

        @Schema(description = "Last update timestamp")
        private Instant updatedAt;
    }

    /**
     * Response DTO for CMS detection result.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "CMS detection result")
    public static class CmsDetectionResponse {

        @Schema(description = "Detected CMS platform")
        private String detectedCms;

        @Schema(description = "Detected CMS version")
        private String version;

        @Schema(description = "Generator meta tag value")
        private String generator;

        @Schema(description = "API endpoint URL if available")
        private String apiEndpoint;

        @Schema(description = "CMS capabilities")
        private CmsCapabilities capabilities;

        @Schema(description = "Connection recommendations")
        private java.util.List<String> recommendations;
    }

    /**
     * CMS capabilities sub-DTO.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "CMS capabilities")
    public static class CmsCapabilities {

        @Schema(description = "Whether REST API is available")
        private Boolean restApi;

        @Schema(description = "Whether XML-RPC is available")
        private Boolean xmlRpc;

        @Schema(description = "Whether Application Passwords are supported")
        private Boolean applicationPasswords;

        @Schema(description = "Whether OAuth is supported")
        private Boolean oauth;
    }

    /**
     * Request DTO for initiating site verification.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Request to initiate site verification")
    public static class VerificationInitRequest {

        @NotNull(message = "Verification method is required")
        @Schema(description = "Method to verify site ownership")
        private VerificationMethod method;
    }

    /**
     * Response DTO for verification initiation.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Verification initiation result")
    public static class VerificationInitResponse {

        @Schema(description = "Verification method")
        private String method;

        @Schema(description = "Verification token")
        private String token;

        @Schema(description = "Instructions for verification")
        private String instructions;

        @Schema(description = "Code snippet to add (for meta tag method)")
        private String codeSnippet;

        @Schema(description = "DNS record to add (for DNS method)")
        private String dnsRecord;

        @Schema(description = "File content (for HTML file method)")
        private String fileContent;
    }

    /**
     * Response DTO for verification check result.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Verification check result")
    public static class VerificationCheckResponse {

        @Schema(description = "Whether verification was successful")
        private Boolean verified;

        @Schema(description = "Verification message")
        private String message;

        @Schema(description = "Verification timestamp if successful")
        private Instant verifiedAt;
    }

    /**
     * Summary DTO for external sites dashboard.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "External sites summary")
    public static class Summary {

        @Schema(description = "Total number of external sites")
        private Integer totalSites;

        @Schema(description = "Number of active sites")
        private Integer activeSites;

        @Schema(description = "Number of verified sites")
        private Integer verifiedSites;

        @Schema(description = "Number of sites with CMS connected")
        private Integer cmsConnectedSites;

        @Schema(description = "Number of sites with analytics connected")
        private Integer analyticsConnectedSites;

        @Schema(description = "Count by site type")
        private Map<String, Integer> countBySiteType;
    }

    /**
     * Simple list item DTO for dropdowns and selectors.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "External site list item for selectors")
    public static class ListItem {

        @Schema(description = "Site ID")
        private UUID id;

        @Schema(description = "Display name")
        private String name;

        @Schema(description = "Site URL")
        private String siteUrl;

        @Schema(description = "Site type")
        private String siteType;

        @Schema(description = "Whether the site is active")
        private Boolean isActive;

        @Schema(description = "Whether CMS is connected")
        private Boolean cmsConnected;
    }
}
