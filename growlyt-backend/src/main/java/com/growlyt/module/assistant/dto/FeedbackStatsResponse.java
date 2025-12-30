package com.growlyt.module.assistant.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for feedback statistics.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Feedback statistics")
public class FeedbackStatsResponse {

    @Schema(description = "Total feedback count")
    private Long totalFeedback;

    @Schema(description = "Helpful feedback count")
    private Long helpfulCount;

    @Schema(description = "Not helpful feedback count")
    private Long notHelpfulCount;

    @Schema(description = "Incorrect feedback count")
    private Long incorrectCount;

    @Schema(description = "Suggestion count")
    private Long suggestionCount;

    @Schema(description = "Average rating (1-5)")
    private Double averageRating;

    @Schema(description = "Positive feedback percentage")
    private Double positivePercentage;
}
