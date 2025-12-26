package com.growlyt.module.content.entity;

import com.growlyt.module.organization.entity.Organization;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Topic cluster for organizing related keywords and content.
 */
@Entity
@Table(name = "keyword_clusters")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KeywordCluster {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String slug;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pillar_keyword_id")
    private Keyword pillarKeyword;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pillar_article_id")
    private Article pillarArticle;

    @Column(name = "total_search_volume")
    @Builder.Default
    private Integer totalSearchVolume = 0;

    @Column(name = "average_difficulty", precision = 5, scale = 2)
    private BigDecimal averageDifficulty;

    @Column(name = "keyword_count")
    @Builder.Default
    private Integer keywordCount = 0;

    @Column
    @Builder.Default
    private String status = "ACTIVE";

    @OneToMany(mappedBy = "cluster", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Keyword> keywords = new ArrayList<>();

    @OneToMany(mappedBy = "cluster", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Article> articles = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    // Business methods

    public void recalculateMetrics() {
        if (keywords == null || keywords.isEmpty()) {
            this.totalSearchVolume = 0;
            this.averageDifficulty = BigDecimal.ZERO;
            this.keywordCount = 0;
            return;
        }

        int totalVolume = 0;
        int totalDifficulty = 0;
        int count = 0;

        for (Keyword keyword : keywords) {
            if (keyword.getSearchVolume() != null) {
                totalVolume += keyword.getSearchVolume();
            }
            if (keyword.getKeywordDifficulty() != null) {
                totalDifficulty += keyword.getKeywordDifficulty();
                count++;
            }
        }

        this.totalSearchVolume = totalVolume;
        this.keywordCount = keywords.size();
        this.averageDifficulty = count > 0
                ? BigDecimal.valueOf(totalDifficulty).divide(BigDecimal.valueOf(count), 2, java.math.RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
    }

    public int getContentCoveragePercent() {
        if (keywordCount == null || keywordCount == 0) {
            return 0;
        }
        long coveredCount = keywords.stream()
                .filter(k -> k.getTargetArticle() != null)
                .count();
        return (int) ((coveredCount * 100) / keywordCount);
    }

    public long getPublishedArticleCount() {
        return articles.stream()
                .filter(a -> a.getStatus() == ContentStatus.PUBLISHED)
                .count();
    }

    public long getInProgressArticleCount() {
        return articles.stream()
                .filter(a -> a.getStatus() == ContentStatus.DRAFT || a.getStatus() == ContentStatus.REVIEW)
                .count();
    }
}
