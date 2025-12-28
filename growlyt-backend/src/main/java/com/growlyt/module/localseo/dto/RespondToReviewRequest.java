package com.growlyt.module.localseo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for responding to a review.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Respond to review request")
public class RespondToReviewRequest {

    @NotBlank(message = "Response text is required")
    @Schema(description = "Response text", required = true)
    private String responseText;

    @Schema(description = "Publish immediately to platform")
    @Builder.Default
    private Boolean publishImmediately = false;
}
