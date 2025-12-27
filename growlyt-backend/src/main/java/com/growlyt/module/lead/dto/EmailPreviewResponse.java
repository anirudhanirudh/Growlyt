package com.growlyt.module.lead.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Email preview response DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Email preview response")
public class EmailPreviewResponse {

    @Schema(description = "Rendered subject")
    private String subject;

    @Schema(description = "Rendered preview text")
    private String previewText;

    @Schema(description = "Rendered HTML content")
    private String htmlContent;

    @Schema(description = "Rendered plain text content")
    private String textContent;
}
