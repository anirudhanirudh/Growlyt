package com.growlyt.module.localseo.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Review entity aggregating reviews from multiple platforms.
 */
@Entity
@Table(name = "reviews")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "gbp_profile_id")
    private UUID gbpProfileId;

    @Column(name = "platform", nullable = false)
    private String platform; // google, yelp, facebook, tripadvisor, trustpilot

    @Column(name = "platform_review_id")
    private String platformReviewId;

    @Column(name = "reviewer_name")
    private String reviewerName;

    @Column(name = "reviewer_avatar_url")
    private String reviewerAvatarUrl;

    @Column(name = "reviewer_profile_url")
    private String reviewerProfileUrl;

    @Column(name = "rating", nullable = false, precision = 2, scale = 1)
    private BigDecimal rating;

    @Column(name = "review_text", columnDefinition = "TEXT")
    private String reviewText;

    @Column(name = "review_date")
    private Instant reviewDate;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "photos", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> photos = new ArrayList<>();

    @Column(name = "response_text", columnDefinition = "TEXT")
    private String responseText;

    @Column(name = "response_date")
    private Instant responseDate;

    @Column(name = "response_author")
    private String responseAuthor;

    @Column(name = "sentiment")
    private String sentiment; // positive, neutral, negative

    @Column(name = "sentiment_score", precision = 4, scale = 3)
    private BigDecimal sentimentScore;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "keywords", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> keywords = new ArrayList<>();

    @Column(name = "is_featured")
    @Builder.Default
    private Boolean isFeatured = false;

    @Column(name = "is_flagged")
    @Builder.Default
    private Boolean isFlagged = false;

    @Column(name = "flag_reason")
    private String flagReason;

    @Column(name = "status")
    @Builder.Default
    private String status = "new"; // new, read, responded, ignored

    @Column(name = "response_drafted")
    @Builder.Default
    private Boolean responseDrafted = false;

    @Column(name = "drafted_response", columnDefinition = "TEXT")
    private String draftedResponse;

    @Column(name = "drafted_response_tone")
    private String draftedResponseTone;

    @Column(name = "drafted_response_generated_at")
    private Instant draftedResponseGeneratedAt;

    @Column(name = "needs_attention")
    @Builder.Default
    private Boolean needsAttention = false;

    @Column(name = "attention_reason")
    private String attentionReason;

    @Column(name = "created_at")
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }
}
