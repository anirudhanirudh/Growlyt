package com.growlyt.module.external.entity;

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
 * Hashtag research data entity.
 */
@Entity
@Table(name = "hashtag_research")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HashtagResearch {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "hashtag", nullable = false)
    private String hashtag;

    @Column(name = "platform", nullable = false, length = 50)
    private String platform;

    @Column(name = "post_count")
    private Long postCount;

    @Column(name = "avg_likes")
    private Integer avgLikes;

    @Column(name = "avg_comments")
    private Integer avgComments;

    @Column(name = "avg_engagement_rate", precision = 5, scale = 2)
    private BigDecimal avgEngagementRate;

    @Column(name = "category", length = 100)
    private String category;

    @Column(name = "difficulty", length = 20)
    private String difficulty; // LOW, MEDIUM, HIGH, VERY_HIGH

    @Column(name = "trending")
    @Builder.Default
    private Boolean trending = false;

    @Column(name = "trending_score")
    private Integer trendingScore;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "related_hashtags", columnDefinition = "text[]")
    @Builder.Default
    private List<String> relatedHashtags = new ArrayList<>();

    @Column(name = "last_updated_at")
    @Builder.Default
    private Instant lastUpdatedAt = Instant.now();

    @Column(name = "created_at")
    @Builder.Default
    private Instant createdAt = Instant.now();

    /**
     * Difficulty levels for hashtags.
     */
    public enum Difficulty {
        LOW, MEDIUM, HIGH, VERY_HIGH
    }
}
