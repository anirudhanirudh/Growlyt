package com.growlyt.module.competitor.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for recommendation action.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Recommendation action request")
public class RecommendationActionRequest {

    @NotBlank(message = "Action is required")
    @Schema(description = "Action to take (accept, dismiss, start, complete)", example = "accept")
    private String action;

    @Schema(description = "Reason for dismissing (required when action is dismiss)")
    private String dismissReason;
}
