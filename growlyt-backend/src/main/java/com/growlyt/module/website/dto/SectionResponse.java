package com.growlyt.module.website.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for a page section.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SectionResponse {

    private UUID id;
    private UUID pageId;

    // Section info
    private String sectionType;
    private String name;
    private String sectionKey;

    // Content and settings
    private Map<String, Object> content;
    private Map<String, Object> settings;

    // Layout
    private Integer sortOrder;
    private Boolean isVisible;

    // Responsive settings
    private Map<String, Object> desktopSettings;
    private Map<String, Object> tabletSettings;
    private Map<String, Object> mobileSettings;

    // Timestamps
    private Instant createdAt;
    private Instant updatedAt;
}
