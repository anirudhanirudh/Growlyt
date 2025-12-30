package com.growlyt.module.assistant.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Request DTO for confirming an action.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Action confirmation request")
public class ActionConfirmRequest {

    @Schema(description = "Parameter modifications")
    private Map<String, Object> modifications;

    @Schema(description = "Reason for confirmation (optional)")
    private String reason;
}
