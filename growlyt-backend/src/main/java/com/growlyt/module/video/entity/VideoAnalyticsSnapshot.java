package com.growlyt.module.video.entity;

import com.growlyt.module.organization.entity.Organization;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

/**
 * Daily analytics snapshot for published videos.
 */
@Entity
@Table(name = "video_analytics_snapshots", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"published_video_id", "snapshot_date"})
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VideoAnalyticsSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "published_video_id")
    private PublishedVideo publishedVideo;

    @Column(name = "snapshot_date", nullable = false)
    private LocalDate snapshotDate;

    @Column
    @Builder.Default
    private Integer views = 0;

    @Column(name = "watch_time_seconds")
    @Builder.Default
    private Long watchTimeSeconds = 0L;

    @Column(name = "avg_view_duration_seconds")
    private Integer avgViewDurationSeconds;

    @Column(name = "avg_view_percentage", precision = 5, scale = 2)
    private BigDecimal avgViewPercentage;

    @Column
    @Builder.Default
    private Integer likes = 0;

    @Column
    @Builder.Default
    private Integer dislikes = 0;

    @Column
    @Builder.Default
    private Integer comments = 0;

    @Column
    @Builder.Default
    private Integer shares = 0;

    @Column(name = "subscribers_gained")
    @Builder.Default
    private Integer subscribersGained = 0;

    @Column(name = "subscribers_lost")
    @Builder.Default
    private Integer subscribersLost = 0;

    @Column
    @Builder.Default
    private Integer impressions = 0;

    @Column(name = "click_through_rate", precision = 5, scale = 4)
    private BigDecimal clickThroughRate;

    @Type(JsonType.class)
    @Column(name = "traffic_sources", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Integer> trafficSources = Map.of();

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> demographics = Map.of();

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Integer> devices = Map.of();

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    // Business methods

    public double getEngagementRate() {
        if (views == null || views == 0) return 0;
        int engagements = (likes != null ? likes : 0) +
                (comments != null ? comments : 0) +
                (shares != null ? shares : 0);
        return (double) engagements / views * 100;
    }

    public int getNetSubscribers() {
        return (subscribersGained != null ? subscribersGained : 0) -
                (subscribersLost != null ? subscribersLost : 0);
    }

    public double getWatchTimeHours() {
        return watchTimeSeconds != null ? watchTimeSeconds / 3600.0 : 0;
    }
}
