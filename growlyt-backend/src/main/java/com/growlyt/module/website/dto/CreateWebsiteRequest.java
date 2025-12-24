package com.growlyt.module.website.dto;

import com.growlyt.module.website.entity.WebsiteType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Request DTO for creating a new website.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateWebsiteRequest {

    @NotBlank(message = "Website name is required")
    @Size(min = 1, max = 255, message = "Name must be between 1 and 255 characters")
    private String name;

    @NotNull(message = "Website type is required")
    private WebsiteType type;

    @NotBlank(message = "Subdomain is required")
    @Size(min = 3, max = 63, message = "Subdomain must be between 3 and 63 characters")
    @Pattern(regexp = "^[a-z0-9]([a-z0-9-]*[a-z0-9])?$",
             message = "Subdomain must be lowercase alphanumeric with optional hyphens, cannot start/end with hyphen")
    private String subdomain;

    private String description;

    /**
     * Business profile ID to use for content generation.
     * Required if generateContent is true.
     */
    private UUID businessProfileId;

    /**
     * Theme ID to apply to the website.
     */
    private UUID themeId;

    /**
     * Whether to auto-generate content using AI.
     */
    @Builder.Default
    private boolean generateContent = true;

    /**
     * Generation configuration (optional).
     */
    private GenerationConfig generationConfig;

    /**
     * Generation configuration.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GenerationConfig {
        private boolean generateImages;
        @Builder.Default
        private String imageStyle = "STOCK"; // STOCK, AI_GENERATED, ILLUSTRATIONS
        private boolean generateTestimonials;
        @Builder.Default
        private int testimonialCount = 3;
    }
}
