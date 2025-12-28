package com.growlyt.module.localseo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Request DTO for creating a GBP Post.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Create GBP Post request")
public class CreateGbpPostRequest {

    @NotBlank(message = "Post type is required")
    @Pattern(regexp = "update|offer|event|product", message = "Post type must be one of: update, offer, event, product")
    @Schema(description = "Post type", required = true)
    private String postType;

    @Schema(description = "Post title")
    private String title;

    @NotBlank(message = "Content is required")
    @Schema(description = "Post content", required = true)
    private String content;

    @Pattern(regexp = "learn_more|book|order|shop|sign_up|call", message = "Invalid CTA type")
    @Schema(description = "CTA type")
    private String ctaType;

    @Schema(description = "CTA URL")
    private String ctaUrl;

    @Schema(description = "Media URL")
    private String mediaUrl;

    @Pattern(regexp = "image|video", message = "Media type must be image or video")
    @Schema(description = "Media type")
    private String mediaType;

    @Schema(description = "Event start date (for event type)")
    private Instant eventStartDate;

    @Schema(description = "Event end date (for event type)")
    private Instant eventEndDate;

    @Schema(description = "Offer code (for offer type)")
    private String offerCode;

    @Schema(description = "Offer terms (for offer type)")
    private String offerTerms;

    @Schema(description = "Scheduled publication time")
    private Instant scheduledAt;

    @Schema(description = "Expiration timestamp")
    private Instant expiresAt;

    @Schema(description = "Publish immediately")
    @Builder.Default
    private Boolean publishImmediately = false;
}
