package com.growlyt.module.website.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for section type (section registry item).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SectionTypeResponse {

    private UUID id;
    private String typeKey;
    private String name;
    private String description;
    private String category;
    private String icon;

    // Schema for building the section
    private Map<String, Object> contentSchema;
    private Map<String, Object> settingsSchema;

    // Defaults to use when creating a new section
    private Map<String, Object> defaultContent;
    private Map<String, Object> defaultSettings;

    // Preview
    private String previewImageUrl;

    // Availability
    private Boolean isPremium;
    private List<String> allowedPageTypes;
    private Integer displayOrder;
}
