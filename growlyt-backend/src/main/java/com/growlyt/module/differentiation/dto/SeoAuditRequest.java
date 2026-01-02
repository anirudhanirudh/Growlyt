package com.growlyt.module.differentiation.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.URL;

/**
 * Request DTO for SEO audit tool.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeoAuditRequest {

    @NotBlank(message = "URL is required")
    @URL(message = "URL must be valid")
    private String url;

    private String email;
}
