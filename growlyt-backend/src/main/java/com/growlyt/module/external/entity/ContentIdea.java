package com.growlyt.module.external.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Content ideas for influencers/creators.
 */
@Entity
@Table(name = "content_ideas")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContentIdea {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "influencer_profile_id")
    private UUID influencerProfileId;

    @Column(name = "title", nullable = false, length = 500)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "content_type", length = 50)
    private String contentType; // VIDEO, IMAGE, CAROUSEL, STORY, REEL, SHORT, POST

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "target_platforms", columnDefinition = "text[]")
    @Builder.Default
    private List<String> targetPlatforms = new ArrayList<>();

    @Column(name = "pillar", length = 100)
    private String pillar;

    @Column(name = "category", length = 100)
    private String category;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "tags", columnDefinition = "text[]")
    @Builder.Default
    private List<String> tags = new ArrayList<>();

    @Column(name = "is_trending")
    @Builder.Default
    private Boolean isTrending = false;

    @Column(name = "trend_score")
    private Integer trendScore;

    @Column(name = "relevance_score")
    private Integer relevanceScore;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "suggested_hashtags", columnDefinition = "text[]")
    @Builder.Default
    private List<String> suggestedHashtags = new ArrayList<>();

    @Column(name = "suggested_caption", columnDefinition = "TEXT")
    private String suggestedCaption;

    @Column(name = "suggested_cta", columnDefinition = "TEXT")
    private String suggestedCta;

    @Column(name = "status", length = 50)
    @Builder.Default
    private String status = "SUGGESTED"; // SUGGESTED, SAVED, IN_PROGRESS, PUBLISHED, ARCHIVED

    @Column(name = "source", length = 50)
    private String source; // AI_GENERATED, TREND_BASED, USER_CREATED, COMPETITOR_INSPIRED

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

    /**
     * Content type enum.
     */
    public enum ContentType {
        VIDEO, IMAGE, CAROUSEL, STORY, REEL, SHORT, POST
    }

    /**
     * Status enum.
     */
    public enum Status {
        SUGGESTED, SAVED, IN_PROGRESS, PUBLISHED, ARCHIVED
    }

    /**
     * Source enum.
     */
    public enum Source {
        AI_GENERATED, TREND_BASED, USER_CREATED, COMPETITOR_INSPIRED
    }
}
