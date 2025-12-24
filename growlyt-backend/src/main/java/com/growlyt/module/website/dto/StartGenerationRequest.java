package com.growlyt.module.website.dto;

import com.growlyt.module.website.entity.WebsiteType;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

/**
 * Request DTO for starting website generation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StartGenerationRequest {

    /**
     * Website ID to generate content for.
     * If null, a new website will be created.
     */
    private UUID websiteId;

    /**
     * Business profile ID to use for content generation.
     */
    @NotNull(message = "Business profile ID is required")
    private UUID businessProfileId;

    /**
     * Theme ID to apply.
     */
    private UUID themeId;

    /**
     * Website type to generate.
     */
    @NotNull(message = "Website type is required")
    private WebsiteType websiteType;

    /**
     * Website name (required if websiteId is null).
     */
    private String websiteName;

    /**
     * Subdomain (required if websiteId is null).
     */
    private String subdomain;

    /**
     * Specific pages to generate. If null, generate all standard pages.
     */
    private List<String> pagesToGenerate;

    /**
     * Whether to generate images.
     */
    @Builder.Default
    private boolean generateImages = true;

    /**
     * Image style for generation.
     * Options: STOCK, AI_GENERATED, ILLUSTRATIONS
     */
    @Builder.Default
    private String imageStyle = "STOCK";

    /**
     * Whether to generate placeholder testimonials.
     */
    @Builder.Default
    private boolean generateTestimonials = true;

    /**
     * Number of testimonials to generate.
     */
    @Builder.Default
    private int testimonialCount = 3;
}
