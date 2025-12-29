package com.growlyt.module.assistant.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Request DTO for adding or updating context.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Context entry request")
public class ContextRequest {

    @NotBlank(message = "Context type is required")
    @Pattern(regexp = "^(business_info|preference|decision|outcome)$",
             message = "Context type must be business_info, preference, decision, or outcome")
    @Schema(description = "Context type", example = "business_info")
    private String contextType;

    @NotBlank(message = "Context key is required")
    @Schema(description = "Context key", example = "industry")
    private String contextKey;

    @NotBlank(message = "Context value is required")
    @Schema(description = "Context value", example = "Professional Services > Accounting")
    private String contextValue;

    @Schema(description = "Expiration timestamp")
    private Instant expiresAt;
}
