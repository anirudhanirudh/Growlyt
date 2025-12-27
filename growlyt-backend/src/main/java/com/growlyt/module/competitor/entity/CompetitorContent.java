package com.growlyt.module.competitor.entity;

import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.Type;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Entity representing discovered competitor content.
 */
@Entity
@Table(name = "competitor_content",
    uniqueConstraints = @UniqueConstraint(columnNames = {"competitor_id", "url"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompetitorContent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competitor_id", nullable = false)
    private Competitor competitor;

    @Column(nullable = false, length = 2000)
    private String url;

    @Column(length = 500)
    private String title;

    @Column(name = "meta_description", columnDefinition = "TEXT")
    private String metaDescription;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "content_type", columnDefinition = "competitor_content_type")
    @Builder.Default
    private CompetitorContentType contentType = CompetitorContentType.OTHER;

    @Column(name = "word_count")
    private Integer wordCount;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(name = "discovered_at")
    @Builder.Default
    private Instant discoveredAt = Instant.now();

    @Column(name = "estimated_traffic")
    private Integer estimatedTraffic;

    @Column(name = "top_keyword")
    private String topKeyword;

    @Column(name = "keyword_count")
    private Integer keywordCount;

    @Column(name = "backlink_count")
    private Integer backlinkCount;

    @Type(JsonType.class)
    @Column(name = "social_shares", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Integer> socialShares = new HashMap<>();

    @Column(name = "content_hash", length = 64)
    private String contentHash;

    @Column(name = "last_checked_at")
    private Instant lastCheckedAt;

    @Column(name = "has_changed")
    @Builder.Default
    private Boolean hasChanged = false;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = new HashMap<>();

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
     * Detect content type from URL.
     */
    public static CompetitorContentType detectContentType(String url) {
        String lowerUrl = url.toLowerCase();
        if (lowerUrl.contains("/blog/") || lowerUrl.contains("/article/") || lowerUrl.contains("/post/")) {
            return CompetitorContentType.BLOG;
        }
        if (lowerUrl.contains("/product/") || lowerUrl.contains("/products/")) {
            return CompetitorContentType.PRODUCT;
        }
        if (lowerUrl.contains("/service/") || lowerUrl.contains("/services/")) {
            return CompetitorContentType.SERVICE;
        }
        if (lowerUrl.contains("/case-study") || lowerUrl.contains("/case-studies")) {
            return CompetitorContentType.CASE_STUDY;
        }
        if (lowerUrl.contains("/landing/") || lowerUrl.contains("/lp/")) {
            return CompetitorContentType.LANDING_PAGE;
        }
        return CompetitorContentType.OTHER;
    }

    /**
     * Calculate total social shares.
     */
    public int getTotalSocialShares() {
        return socialShares.values().stream().mapToInt(Integer::intValue).sum();
    }
}
