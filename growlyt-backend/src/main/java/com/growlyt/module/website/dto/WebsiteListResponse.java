package com.growlyt.module.website.dto;

import com.growlyt.module.website.entity.GenerationStatus;
import com.growlyt.module.website.entity.WebsiteStatus;
import com.growlyt.module.website.entity.WebsiteType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Simplified response DTO for website list items.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WebsiteListResponse {

    private UUID id;
    private String name;
    private WebsiteType type;
    private WebsiteStatus status;
    private String subdomain;
    private String customDomain;
    private GenerationStatus generationStatus;
    private Integer generationProgress;
    private Instant publishedAt;
    private int pageCount;
    private String previewUrl;
    private String liveUrl;
    private String themeName;
    private Instant createdAt;
    private Instant updatedAt;
}
