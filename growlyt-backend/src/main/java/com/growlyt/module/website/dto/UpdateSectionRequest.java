package com.growlyt.module.website.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Request DTO for updating a section.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateSectionRequest {

    @Size(max = 255, message = "Name must be at most 255 characters")
    private String name;

    // Content update - will merge with existing content
    private Map<String, Object> content;

    // Settings update - will merge with existing settings
    private Map<String, Object> settings;

    // If true, replace content entirely instead of merging
    private Boolean replaceContent;

    // If true, replace settings entirely instead of merging
    private Boolean replaceSettings;

    // Visibility
    private Boolean isVisible;

    // Responsive overrides
    private Map<String, Object> desktopSettings;
    private Map<String, Object> tabletSettings;
    private Map<String, Object> mobileSettings;
}
