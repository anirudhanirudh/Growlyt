package com.growlyt.module.organization.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Request DTO for updating an organization.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateOrganizationRequest {

    @Size(min = 2, max = 255, message = "Organization name must be between 2 and 255 characters")
    private String name;

    private String websiteUrl;
    private String industry;
    private String companySize;
    private String timezone;
    private Map<String, Object> settings;
}
