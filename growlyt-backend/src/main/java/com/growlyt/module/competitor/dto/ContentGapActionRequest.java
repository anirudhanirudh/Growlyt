package com.growlyt.module.competitor.dto;

import com.growlyt.module.competitor.entity.ContentGapStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for content gap action.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Content gap action request")
public class ContentGapActionRequest {

    @NotNull(message = "Action is required")
    @Schema(description = "Action to take", example = "PLANNED")
    private ContentGapStatus action;

    @Schema(description = "Notes about the action")
    private String notes;

    @Schema(description = "Generate content brief if planning")
    @Builder.Default
    private Boolean generateBrief = false;
}
