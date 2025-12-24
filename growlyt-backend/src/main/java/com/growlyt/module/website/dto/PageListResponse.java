package com.growlyt.module.website.dto;

import com.growlyt.module.website.entity.PageStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Page list item response DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageListResponse {

    private UUID id;
    private UUID websiteId;

    // Basic Info
    private String title;
    private String slug;
    private String pageType;

    // Status
    private PageStatus status;
    private Boolean isInNavigation;
    private String navigationLabel;
    private Integer sortOrder;

    // Version
    private Integer version;
    private Integer publishedVersion;
    private Boolean hasUnpublishedChanges;

    // Counts
    private Integer sectionCount;

    // Hierarchy
    private UUID parentId;
    private Integer childCount;

    // Timestamps
    private Instant publishedAt;
    private Instant updatedAt;
}
