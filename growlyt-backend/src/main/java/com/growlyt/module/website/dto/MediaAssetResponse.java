package com.growlyt.module.website.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for media asset.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MediaAssetResponse {

    private UUID id;
    private UUID organizationId;
    private UUID websiteId;

    // File info
    private String fileName;
    private String originalName;
    private String fileType;
    private String mimeType;
    private Integer fileSize;
    private String fileSizeFormatted;
    private String fileExtension;

    // URLs
    private String url;
    private String thumbnailUrl;

    // Image dimensions
    private Integer width;
    private Integer height;
    private String aspectRatio;

    // Alt text
    private String altText;

    // Organization
    private String folder;
    private List<String> tags;
    private Map<String, Object> metadata;

    // Usage
    private Integer usageCount;

    // Timestamps
    private Instant createdAt;
    private Instant updatedAt;
}
