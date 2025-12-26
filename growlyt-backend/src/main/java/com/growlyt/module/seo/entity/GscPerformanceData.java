package com.growlyt.module.seo.entity;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.website.entity.Website;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Google Search Console performance data entity.
 */
@Entity
@Table(name = "gsc_performance_data")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GscPerformanceData {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "website_id", nullable = false)
    private Website website;

    // Dimensions
    @Column(nullable = false)
    private LocalDate date;

    @Column(columnDefinition = "TEXT")
    private String query;

    @Column(columnDefinition = "TEXT")
    private String page;

    @Column(length = 10)
    private String country;

    @Column(length = 20)
    private String device;

    // Metrics
    @Column
    @Builder.Default
    private Integer clicks = 0;

    @Column
    @Builder.Default
    private Integer impressions = 0;

    @Column(precision = 7, scale = 6)
    private BigDecimal ctr;

    @Column(precision = 5, scale = 2)
    private BigDecimal position;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;
}
