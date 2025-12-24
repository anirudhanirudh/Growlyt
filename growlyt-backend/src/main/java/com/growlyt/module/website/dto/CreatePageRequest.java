package com.growlyt.module.website.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.UUID;

/**
 * Request DTO for creating a new page.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatePageRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must be at most 255 characters")
    private String title;

    @NotBlank(message = "Slug is required")
    @Size(max = 255, message = "Slug must be at most 255 characters")
    @Pattern(regexp = "^[a-z0-9-/]+$|^/$", message = "Slug must contain only lowercase letters, numbers, hyphens, and slashes")
    private String slug;

    @NotBlank(message = "Page type is required")
    private String pageType;

    @Size(max = 1000, message = "Description must be at most 1000 characters")
    private String description;

    // Optional template
    private String templateId;
    private Map<String, Object> templateSettings;

    // Initial content
    private Map<String, Object> content;

    // Navigation settings
    @Builder.Default
    private Boolean isInNavigation = true;
    private String navigationLabel;

    // Hierarchy
    private UUID parentId;

    // SEO
    private SeoSettings seo;

    /**
     * SEO settings DTO.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SeoSettings {
        @Size(max = 255, message = "Meta title must be at most 255 characters")
        private String metaTitle;

        @Size(max = 500, message = "Meta description must be at most 500 characters")
        private String metaDescription;

        @Size(max = 255, message = "OG title must be at most 255 characters")
        private String ogTitle;

        @Size(max = 500, message = "OG description must be at most 500 characters")
        private String ogDescription;

        private String ogImageUrl;
        private String canonicalUrl;
        private Boolean noIndex;
    }
}
