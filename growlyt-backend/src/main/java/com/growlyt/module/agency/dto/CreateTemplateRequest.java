package com.growlyt.module.agency.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Request DTO for creating a template.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateTemplateRequest {

    @NotBlank(message = "Template type is required")
    @Pattern(regexp = "^(content_strategy|website_theme|email_sequence|report|seo_settings|lead_capture)$",
             message = "Invalid template type")
    private String type;

    @NotBlank(message = "Template name is required")
    @Size(min = 2, max = 255, message = "Template name must be between 2 and 255 characters")
    private String name;

    @Size(max = 2000, message = "Description must be at most 2000 characters")
    private String description;

    @Size(max = 100, message = "Industry must be at most 100 characters")
    private String industry;

    @NotNull(message = "Template data is required")
    private Map<String, Object> templateData;

    private Boolean isPublic = false;
}
