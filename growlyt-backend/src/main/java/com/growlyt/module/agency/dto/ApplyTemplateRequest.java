package com.growlyt.module.agency.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Request DTO for applying a template to clients.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplyTemplateRequest {

    @NotEmpty(message = "At least one client ID is required")
    private List<UUID> clientIds;

    private Map<String, Object> customizations;

    private Boolean overwriteExisting = false;
}
