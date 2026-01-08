package com.growlyt.module.content.entity;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.website.entity.WebsitePage;
import io.hypersistence.utils.hibernate.type.array.ListArrayType;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Keyword entity for SEO research and tracking.
 */
@Entity
@Table(name = "keywords")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Keyword {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Column(nullable = false, length = 500)
    private String keyword;

    @Column(name = "search_volume")
    private Integer searchVolume;

    @Column(name = "keyword_difficulty")
    private Integer keywordDifficulty;

    @Column(precision = 10, scale = 2)
    private BigDecimal cpc;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "search_intent", columnDefinition = "search_intent")
    private SearchIntent searchIntent;

    @Column
    private String trend;

    @Type(ListArrayType.class)
    @Column(name = "serp_features", columnDefinition = "text[]")
    @Builder.Default
    private List<String> serpFeatures = new ArrayList<>();

    @Column(name = "serp_position")
    private Integer serpPosition;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(columnDefinition = "keyword_priority")
    private KeywordPriority priority;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cluster_id")
    private KeywordCluster cluster;

    @Column(name = "is_primary")
    @Builder.Default
    private Boolean isPrimary = false;

    @Column(name = "is_tracked")
    @Builder.Default
    private Boolean isTracked = false;

    @Column(name = "last_serp_check")
    private Instant lastSerpCheck;

    @Type(JsonType.class)
    @Column(name = "position_history", columnDefinition = "jsonb")
    @Builder.Default
    private List<PositionHistoryEntry> positionHistory = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_page_id")
    private WebsitePage targetPage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_article_id")
    private Article targetArticle;

    @Column
    private String source;

    @Column(name = "discovered_at")
    @Builder.Default
    private Instant discoveredAt = Instant.now();

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    // Business methods

    public void startTracking() {
        this.isTracked = true;
    }

    public void stopTracking() {
        this.isTracked = false;
    }

    public void updatePosition(int newPosition) {
        Integer previousPosition = this.serpPosition;
        this.serpPosition = newPosition;
        this.lastSerpCheck = Instant.now();

        if (positionHistory == null) {
            positionHistory = new ArrayList<>();
        }

        positionHistory.add(new PositionHistoryEntry(
                Instant.now(),
                newPosition,
                previousPosition != null ? previousPosition - newPosition : null
        ));

        // Keep only last 90 days of history
        if (positionHistory.size() > 90) {
            positionHistory = new ArrayList<>(positionHistory.subList(positionHistory.size() - 90, positionHistory.size()));
        }
    }

    public Integer getPositionChange() {
        if (positionHistory == null || positionHistory.size() < 2) {
            return null;
        }
        PositionHistoryEntry latest = positionHistory.get(positionHistory.size() - 1);
        PositionHistoryEntry previous = positionHistory.get(positionHistory.size() - 2);
        return previous.getPosition() - latest.getPosition();
    }

    public boolean isQuickWin() {
        return keywordDifficulty != null && keywordDifficulty <= 30
                && searchIntent != null && (searchIntent == SearchIntent.COMMERCIAL || searchIntent == SearchIntent.TRANSACTIONAL);
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PositionHistoryEntry {
        private Instant date;
        private Integer position;
        private Integer change;
    }
}
