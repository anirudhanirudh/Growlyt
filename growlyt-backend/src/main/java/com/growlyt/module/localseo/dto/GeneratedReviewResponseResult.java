package com.growlyt.module.localseo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Result DTO for AI-generated review response.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "AI-generated review response result")
public class GeneratedReviewResponseResult {

    @Schema(description = "Primary suggested response")
    private String suggestedResponse;

    @Schema(description = "Alternative response options")
    private List<String> alternatives;

    @Schema(description = "Tone used for generation")
    private String tone;

    @Schema(description = "Key points addressed")
    private List<String> keyPointsAddressed;

    @Schema(description = "Confidence score (0-1)")
    private Double confidenceScore;
}
