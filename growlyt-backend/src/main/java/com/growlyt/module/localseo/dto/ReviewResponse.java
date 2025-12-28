package com.growlyt.module.localseo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Review response DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Review details")
public class ReviewResponse {

    @Schema(description = "Review ID")
    private UUID id;

    @Schema(description = "Platform: google, yelp, facebook, etc.")
    private String platform;

    @Schema(description = "Platform icon name")
    private String platformIcon;

    @Schema(description = "Reviewer name")
    private String reviewerName;

    @Schema(description = "Reviewer avatar URL")
    private String reviewerAvatarUrl;

    @Schema(description = "Reviewer profile URL")
    private String reviewerProfileUrl;

    @Schema(description = "Rating (1.0-5.0)")
    private BigDecimal rating;

    @Schema(description = "Review text")
    private String reviewText;

    @Schema(description = "Review date")
    private Instant reviewDate;

    @Schema(description = "Review photos")
    private List<String> photos;

    @Schema(description = "Sentiment: positive, neutral, negative")
    private String sentiment;

    @Schema(description = "Sentiment score (-1.0 to 1.0)")
    private BigDecimal sentimentScore;

    @Schema(description = "Extracted keywords")
    private List<String> keywords;

    @Schema(description = "Review status: new, read, responded, ignored")
    private String status;

    @Schema(description = "Has existing response")
    private Boolean hasResponse;

    @Schema(description = "Response text if exists")
    private String responseText;

    @Schema(description = "Response date if exists")
    private Instant responseDate;

    @Schema(description = "Response author if exists")
    private String responseAuthor;

    @Schema(description = "Has drafted response")
    private Boolean hasDraftedResponse;

    @Schema(description = "Drafted response text")
    private String draftedResponse;

    @Schema(description = "Drafted response tone")
    private String draftedResponseTone;

    @Schema(description = "Is featured review")
    private Boolean isFeatured;

    @Schema(description = "Is flagged review")
    private Boolean isFlagged;

    @Schema(description = "Flag reason if flagged")
    private String flagReason;

    @Schema(description = "Needs attention")
    private Boolean needsAttention;

    @Schema(description = "Attention reason")
    private String attentionReason;

    @Schema(description = "Created timestamp")
    private Instant createdAt;

    @Schema(description = "Updated timestamp")
    private Instant updatedAt;
}
