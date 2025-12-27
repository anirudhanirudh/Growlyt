package com.growlyt.module.lead.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Lead capture response DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Lead capture response")
public class LeadCaptureResponse {

    @Schema(description = "Whether the capture was successful")
    private boolean success;

    @Schema(description = "Created or updated lead ID")
    private UUID leadId;

    @Schema(description = "Success message to display")
    private String message;

    @Schema(description = "Redirect URL if configured")
    private String redirect;

    @Schema(description = "Whether this was a new lead or existing")
    private boolean isNew;
}
