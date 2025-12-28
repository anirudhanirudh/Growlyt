package com.growlyt.module.cro.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for variant assignment.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Variant assignment response")
public class VariantAssignmentResponse {

    @Schema(description = "Experiment ID")
    private UUID experimentId;

    @Schema(description = "Assigned variant ID")
    private UUID variantId;

    @Schema(description = "Variant name")
    private String variantName;

    @Schema(description = "Is control variant")
    private Boolean isControl;

    @Schema(description = "DOM changes to apply")
    private List<Map<String, Object>> changes;

    @Schema(description = "Redirect URL if redirect test")
    private String redirectUrl;
}
