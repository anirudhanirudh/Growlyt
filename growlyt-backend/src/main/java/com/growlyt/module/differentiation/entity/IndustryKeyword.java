package com.growlyt.module.differentiation.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Industry-specific keyword database.
 */
@Entity
@Table(name = "industry_keywords",
       uniqueConstraints = @UniqueConstraint(columnNames = {"industry_id", "keyword"}))
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IndustryKeyword {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "industry_id", nullable = false)
    private IndustryVertical industry;

    @Column(nullable = false, length = 500)
    private String keyword;

    @Column(name = "search_volume")
    private Integer searchVolume;

    @Column(name = "keyword_difficulty")
    private Integer keywordDifficulty;

    @Column(precision = 10, scale = 2)
    private BigDecimal cpc;

    @Column(length = 50)
    private String intent;

    @Column(name = "funnel_stage", length = 50)
    private String funnelStage;

    @Column(name = "content_type_suggestion", length = 50)
    private String contentTypeSuggestion;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "seasonal_trend", columnDefinition = "jsonb")
    private Map<String, Integer> seasonalTrend;

    @Column(name = "is_verified")
    @Builder.Default
    private Boolean isVerified = false;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();
}
