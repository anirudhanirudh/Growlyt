package com.growlyt.module.onboarding.entity;

import io.hypersistence.utils.hibernate.type.array.ListArrayType;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.*;

/**
 * Competitor analysis snapshot.
 */
@Entity
@Table(name = "competitor_snapshots")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompetitorSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_profile_id", nullable = false)
    private BusinessProfile businessProfile;

    // ========== Competitor Info ==========

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String url;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "logo_url", columnDefinition = "TEXT")
    private String logoUrl;

    // ========== Estimated Metrics ==========

    @Column(name = "estimated_traffic")
    private Integer estimatedTraffic;

    @Column(name = "estimated_keywords")
    private Integer estimatedKeywords;

    @Column(name = "estimated_backlinks")
    private Integer estimatedBacklinks;

    @Column(name = "domain_authority")
    private Integer domainAuthority;

    // ========== Content Analysis ==========

    @Column(name = "content_count")
    private Integer contentCount;

    @Type(ListArrayType.class)
    @Column(name = "content_topics", columnDefinition = "TEXT[]")
    @Builder.Default
    private List<String> contentTopics = new ArrayList<>();

    @Column(name = "publishing_frequency", length = 100)
    private String publishingFrequency;

    // ========== Social Presence ==========

    @Type(JsonType.class)
    @Column(name = "social_followers", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Integer> socialFollowers = new HashMap<>();

    // ========== Strengths & Weaknesses ==========

    @Type(ListArrayType.class)
    @Column(columnDefinition = "TEXT[]")
    @Builder.Default
    private List<String> strengths = new ArrayList<>();

    @Type(ListArrayType.class)
    @Column(columnDefinition = "TEXT[]")
    @Builder.Default
    private List<String> weaknesses = new ArrayList<>();

    // ========== Analysis Data ==========

    @Type(JsonType.class)
    @Column(name = "analysis_data", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> analysisData = new HashMap<>();

    // ========== Status ==========

    @Column(name = "rank_position")
    @Builder.Default
    private Integer rankPosition = 1;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    // ========== Timestamps ==========

    @Column(name = "analyzed_at")
    @Builder.Default
    private Instant analyzedAt = Instant.now();

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    // ========== Helper Methods ==========

    /**
     * Get total social followers across all platforms.
     */
    public int getTotalSocialFollowers() {
        if (socialFollowers == null) return 0;
        return socialFollowers.values().stream()
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .sum();
    }

    /**
     * Get follower count for a specific platform.
     */
    public Integer getFollowersFor(String platform) {
        if (socialFollowers == null) return null;
        return socialFollowers.get(platform.toLowerCase());
    }

    /**
     * Check if this competitor has a higher domain authority.
     */
    public boolean hasHigherDomainAuthority(int threshold) {
        return domainAuthority != null && domainAuthority >= threshold;
    }

    /**
     * Get the domain from the URL.
     */
    public String getDomain() {
        if (url == null) return null;
        try {
            String cleanUrl = url.replaceFirst("^(https?://)?", "")
                                 .replaceFirst("^www\\.", "");
            int slashIndex = cleanUrl.indexOf('/');
            return slashIndex > 0 ? cleanUrl.substring(0, slashIndex) : cleanUrl;
        } catch (Exception e) {
            return url;
        }
    }

    /**
     * Deactivate this competitor.
     */
    public void deactivate() {
        this.isActive = false;
    }

    /**
     * Refresh the analysis timestamp.
     */
    public void refreshAnalysis() {
        this.analyzedAt = Instant.now();
    }

    /**
     * Get business profile ID.
     */
    public UUID getBusinessProfileId() {
        return businessProfile != null ? businessProfile.getId() : null;
    }

    /**
     * Check if the analysis is recent (within last 7 days).
     */
    public boolean isAnalysisRecent() {
        if (analyzedAt == null) return false;
        return analyzedAt.isAfter(Instant.now().minusSeconds(7 * 24 * 60 * 60));
    }
}
