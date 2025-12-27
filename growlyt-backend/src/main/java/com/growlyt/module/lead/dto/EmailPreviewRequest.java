package com.growlyt.module.lead.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.UUID;

/**
 * Email preview request DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Email preview request")
public class EmailPreviewRequest {

    @Schema(description = "Lead ID to use for preview data")
    private UUID leadId;

    @Schema(description = "Custom sample data for preview")
    private Map<String, String> sampleData;
}
