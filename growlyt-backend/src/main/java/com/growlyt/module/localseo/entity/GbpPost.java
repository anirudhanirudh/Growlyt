package com.growlyt.module.localseo.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

/**
 * Google Business Profile post entity (updates, offers, events, products).
 */
@Entity
@Table(name = "gbp_posts")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GbpPost {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "gbp_profile_id", nullable = false)
    private UUID gbpProfileId;

    @Column(name = "google_post_id")
    private String googlePostId;

    @Column(name = "post_type", nullable = false)
    private String postType; // update, offer, event, product

    @Column(name = "title")
    private String title;

    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "cta_type")
    private String ctaType; // learn_more, book, order, shop, sign_up, call

    @Column(name = "cta_url")
    private String ctaUrl;

    @Column(name = "media_url")
    private String mediaUrl;

    @Column(name = "media_type")
    private String mediaType; // image, video

    @Column(name = "event_start_date")
    private Instant eventStartDate;

    @Column(name = "event_end_date")
    private Instant eventEndDate;

    @Column(name = "offer_code")
    private String offerCode;

    @Column(name = "offer_terms", columnDefinition = "TEXT")
    private String offerTerms;

    @Column(name = "status")
    @Builder.Default
    private String status = "draft"; // draft, scheduled, published, expired, failed

    @Column(name = "scheduled_at")
    private Instant scheduledAt;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "views")
    @Builder.Default
    private Integer views = 0;

    @Column(name = "clicks")
    @Builder.Default
    private Integer clicks = 0;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "created_at")
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @Column(name = "created_by")
    private UUID createdBy;

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }
}
