package com.growlyt.module.competitor.entity;

import io.hypersistence.utils.hibernate.type.array.ListArrayType;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

/**
 * Entity representing a topic cluster identified through content clustering.
 * Groups related competitor content by topic using TF-IDF + K-Means.
 */
@Entity
@Table(name = "topic_clusters")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TopicCluster {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competitor_id", nullable = false)
    private Competitor competitor;

    @Column(name = "cluster_index", nullable = false)
    private Integer clusterIndex;

    @Column(length = 255)
    private String label;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Type(ListArrayType.class)
    @Column(name = "top_keywords", columnDefinition = "text[]")
    @Builder.Default
    private List<String> topKeywords = new ArrayList<>();

    @Column(name = "content_count")
    @Builder.Default
    private Integer contentCount = 0;

    @Type(ListArrayType.class)
    @Column(name = "content_ids", columnDefinition = "uuid[]")
    @Builder.Default
    private List<UUID> contentIds = new ArrayList<>();

    @Column(name = "total_estimated_traffic")
    @Builder.Default
    private Integer totalEstimatedTraffic = 0;

    @Column(name = "avg_word_count")
    @Builder.Default
    private Integer avgWordCount = 0;

    @Column(name = "avg_internal_links", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal avgInternalLinks = BigDecimal.ZERO;

    @Column(name = "is_pillar_topic")
    @Builder.Default
    private Boolean isPillarTopic = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pillar_content_id")
    private CompetitorContent pillarContent;

    @Column(name = "depth_score")
    @Builder.Default
    private Integer depthScore = 0;

    @Type(JsonType.class)
    @Column(name = "centroid_vector", columnDefinition = "jsonb")
    private Map<String, Double> centroidVector;

    @Column(name = "created_at", updatable = false)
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
     * Add content to this cluster.
     */
    public void addContent(UUID contentId, Integer wordCount, Integer internalLinks, Integer traffic) {
        if (!contentIds.contains(contentId)) {
            contentIds.add(contentId);
            contentCount = contentIds.size();

            // Update running averages
            int totalWords = avgWordCount * (contentCount - 1) + (wordCount != null ? wordCount : 0);
            avgWordCount = totalWords / contentCount;

            double totalLinks = avgInternalLinks.doubleValue() * (contentCount - 1) +
                               (internalLinks != null ? internalLinks : 0);
            avgInternalLinks = BigDecimal.valueOf(totalLinks / contentCount);

            totalEstimatedTraffic += (traffic != null ? traffic : 0);
        }
    }

    /**
     * Calculate depth score based on content metrics.
     * Score 0-100 based on content count, word count, and internal linking.
     */
    public void calculateDepthScore() {
        int score = 0;

        // Content count contribution (max 40 points)
        score += Math.min(40, contentCount * 8);

        // Average word count contribution (max 30 points)
        if (avgWordCount >= 2000) {
            score += 30;
        } else if (avgWordCount >= 1000) {
            score += 20;
        } else if (avgWordCount >= 500) {
            score += 10;
        }

        // Internal linking contribution (max 30 points)
        double avgLinks = avgInternalLinks.doubleValue();
        if (avgLinks >= 10) {
            score += 30;
        } else if (avgLinks >= 5) {
            score += 20;
        } else if (avgLinks >= 2) {
            score += 10;
        }

        this.depthScore = Math.min(100, score);
    }

    /**
     * Identify if this cluster represents a pillar topic.
     * Pillar topics have high depth scores and good internal linking.
     */
    public void evaluatePillarStatus() {
        this.isPillarTopic = depthScore >= 60 && avgInternalLinks.doubleValue() >= 5;
    }

    /**
     * Get content IDs as a set for fast lookup.
     */
    public Set<UUID> getContentIdSet() {
        return new HashSet<>(contentIds);
    }
}
