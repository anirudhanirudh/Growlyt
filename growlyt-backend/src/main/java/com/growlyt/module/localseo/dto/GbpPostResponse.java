package com.growlyt.module.localseo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * GBP Post response DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Google Business Profile post")
public class GbpPostResponse {

    @Schema(description = "Post ID")
    private UUID id;

    @Schema(description = "GBP Profile ID")
    private UUID gbpProfileId;

    @Schema(description = "Google post ID")
    private String googlePostId;

    @Schema(description = "Post type: update, offer, event, product")
    private String postType;

    @Schema(description = "Post title")
    private String title;

    @Schema(description = "Post content")
    private String content;

    @Schema(description = "CTA type: learn_more, book, order, shop, sign_up, call")
    private String ctaType;

    @Schema(description = "CTA URL")
    private String ctaUrl;

    @Schema(description = "Media URL")
    private String mediaUrl;

    @Schema(description = "Media type: image, video")
    private String mediaType;

    @Schema(description = "Event start date")
    private Instant eventStartDate;

    @Schema(description = "Event end date")
    private Instant eventEndDate;

    @Schema(description = "Offer code")
    private String offerCode;

    @Schema(description = "Offer terms")
    private String offerTerms;

    @Schema(description = "Post status: draft, scheduled, published, expired, failed")
    private String status;

    @Schema(description = "Scheduled publication time")
    private Instant scheduledAt;

    @Schema(description = "Published timestamp")
    private Instant publishedAt;

    @Schema(description = "Expiration timestamp")
    private Instant expiresAt;

    @Schema(description = "View count")
    private Integer views;

    @Schema(description = "Click count")
    private Integer clicks;

    @Schema(description = "Error message if failed")
    private String errorMessage;

    @Schema(description = "Created timestamp")
    private Instant createdAt;

    @Schema(description = "Updated timestamp")
    private Instant updatedAt;
}
