package com.growlyt.module.reporting.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

/**
 * Daily keyword ranking snapshots for trend analysis.
 */
@Entity
@Table(name = "keyword_rankings_history",
       uniqueConstraints = @UniqueConstraint(columnNames = {"keyword_id", "snapshot_date"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KeywordRankingsHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "keyword_id", nullable = false)
    private UUID keywordId;

    @Column(name = "snapshot_date", nullable = false)
    private LocalDate snapshotDate;

    @Column(name = "position")
    private Integer position;

    @Column(name = "previous_position")
    private Integer previousPosition;

    @Column(name = "position_change")
    private Integer positionChange;

    @Column(name = "search_volume")
    private Integer searchVolume;

    @Column(name = "impressions")
    @Builder.Default
    private Integer impressions = 0;

    @Column(name = "clicks")
    @Builder.Default
    private Integer clicks = 0;

    @Column(name = "ctr", precision = 5, scale = 4)
    private BigDecimal ctr;

    @Column(name = "ranking_url", length = 2000)
    private String rankingUrl;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = Map.of();

    @Column(name = "created_at")
    @Builder.Default
    private Instant createdAt = Instant.now();
}
