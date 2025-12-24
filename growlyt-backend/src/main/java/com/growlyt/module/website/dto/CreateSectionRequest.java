package com.growlyt.module.website.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Request DTO for creating a new section.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateSectionRequest {

    @NotBlank(message = "Section type is required")
    private String sectionType;

    @Size(max = 255, message = "Name must be at most 255 characters")
    private String name;

    // Content - JSON object with section-specific fields
    private Map<String, Object> content;

    // Settings - JSON object with section-specific settings
    private Map<String, Object> settings;

    // Position - if null, add to end
    private Integer sortOrder;

    // Visibility
    @Builder.Default
    private Boolean isVisible = true;

    // Responsive overrides
    private Map<String, Object> desktopSettings;
    private Map<String, Object> tabletSettings;
    private Map<String, Object> mobileSettings;
}
