package com.growlyt.module.external.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Trending topics entity.
 */
@Entity
@Table(name = "trending_topics")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrendingTopic {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "topic", nullable = false, length = 500)
    private String topic;

    @Column(name = "platform", nullable = false, length = 50)
    private String platform;

    @Column(name = "region", length = 10)
    @Builder.Default
    private String region = "US";

    @Column(name = "volume")
    private Integer volume;

    @Column(name = "velocity")
    private Integer velocity;

    @Column(name = "trend_score")
    private Integer trendScore;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "related_hashtags", columnDefinition = "text[]")
    @Builder.Default
    private List<String> relatedHashtags = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "sample_posts", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> samplePosts = new ArrayList<>();

    @Column(name = "first_seen_at")
    @Builder.Default
    private Instant firstSeenAt = Instant.now();

    @Column(name = "last_seen_at")
    @Builder.Default
    private Instant lastSeenAt = Instant.now();

    @Column(name = "peak_at")
    private Instant peakAt;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;
}
