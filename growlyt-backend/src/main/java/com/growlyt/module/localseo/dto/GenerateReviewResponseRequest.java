package com.growlyt.module.localseo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for generating AI review response.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Generate AI review response request")
public class GenerateReviewResponseRequest {

    @Pattern(regexp = "professional|friendly|apologetic|empathetic", message = "Invalid tone")
    @Schema(description = "Response tone")
    @Builder.Default
    private String tone = "professional";

    @Schema(description = "Include call-to-action in response")
    @Builder.Default
    private Boolean includeCallToAction = true;

    @Schema(description = "Mention specific details from review")
    @Builder.Default
    private Boolean mentionSpecifics = true;

    @Schema(description = "Custom instructions for AI")
    private String customInstructions;
}
