package com.growlyt.module.website.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

/**
 * Request DTO for publishing a website.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PublishRequest {

    /**
     * Publish type: FULL (all pages), INCREMENTAL (only changed pages), PAGE_ONLY (specific pages)
     */
    @Builder.Default
    private String publishType = "FULL";

    /**
     * Whether to include pages that are still in draft status.
     */
    @Builder.Default
    private Boolean includeUnpublishedPages = false;

    /**
     * Whether to purge CDN cache after publishing.
     */
    @Builder.Default
    private Boolean purgeCache = true;

    /**
     * Specific page IDs to publish (only used when publishType is PAGE_ONLY).
     */
    private List<UUID> pageIds;

    /**
     * Optional commit message for this publish.
     */
    private String message;
}
