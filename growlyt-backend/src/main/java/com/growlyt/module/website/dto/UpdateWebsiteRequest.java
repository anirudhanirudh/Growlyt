package com.growlyt.module.website.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.UUID;

/**
 * Request DTO for updating a website.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateWebsiteRequest {

    @Size(min = 1, max = 255, message = "Name must be between 1 and 255 characters")
    private String name;

    private String description;

    /**
     * Theme ID to apply.
     */
    private UUID themeId;

    /**
     * Theme settings overrides.
     */
    private Map<String, Object> themeSettings;

    /**
     * Brand color overrides.
     */
    private Map<String, String> brandColors;

    /**
     * Typography settings.
     */
    private Map<String, Object> typography;

    /**
     * Custom CSS (for advanced users).
     */
    private String customCss;

    /**
     * SEO settings.
     */
    private SeoSettings seo;

    /**
     * Analytics settings.
     */
    private AnalyticsSettings analytics;

    /**
     * SEO settings DTO.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SeoSettings {
        @Size(max = 255, message = "Site title must be at most 255 characters")
        private String siteTitle;

        @Size(max = 500, message = "Site description must be at most 500 characters")
        private String siteDescription;

        private String faviconUrl;
        private String ogImageUrl;
        private String robotsTxt;
    }

    /**
     * Analytics settings DTO.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AnalyticsSettings {
        @Size(max = 50, message = "Google Analytics ID must be at most 50 characters")
        private String googleAnalyticsId;

        @Size(max = 50, message = "Google Tag Manager ID must be at most 50 characters")
        private String googleTagManagerId;

        @Size(max = 50, message = "Facebook Pixel ID must be at most 50 characters")
        private String facebookPixelId;

        private String customHeadScripts;
        private String customBodyScripts;
    }
}
