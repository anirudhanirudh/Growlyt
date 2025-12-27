package com.growlyt.module.lead.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Create email template request DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Create email template request")
public class CreateEmailTemplateRequest {

    @NotBlank(message = "Template name is required")
    @Schema(description = "Template name", required = true)
    private String name;

    @NotBlank(message = "Email subject is required")
    @Schema(description = "Email subject", required = true)
    private String subject;

    @Schema(description = "Preview text")
    private String previewText;

    @NotBlank(message = "HTML content is required")
    @Schema(description = "HTML content", required = true)
    private String htmlContent;

    @Schema(description = "Plain text content")
    private String textContent;

    @Schema(description = "Template type")
    private String templateType;
}
