package com.growlyt.module.differentiation.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.UUID;

/**
 * Request DTO for using an industry template.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UseTemplateRequest {

    @NotNull(message = "Website ID is required")
    private UUID websiteId;

    private String targetKeyword;

    private Map<String, String> variableValues;

    private Boolean generateImmediately;
}
