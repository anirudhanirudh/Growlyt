package com.growlyt.module.cro.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for experiment variants.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Experiment variant details")
public class ExperimentVariantResponse {

    @Schema(description = "Variant ID")
    private UUID id;

    @Schema(description = "Variant name")
    private String name;

    @Schema(description = "Is this the control variant")
    private Boolean isControl;

    @Schema(description = "Traffic weight percentage")
    private Integer trafficWeight;

    @Schema(description = "DOM changes")
    private List<Map<String, Object>> changes;

    @Schema(description = "Redirect URL for redirect tests")
    private String redirectUrl;

    @Schema(description = "Description")
    private String description;

    @Schema(description = "Created timestamp")
    private Instant createdAt;
}
