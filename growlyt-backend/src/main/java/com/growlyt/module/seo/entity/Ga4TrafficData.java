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
 * Google Analytics 4 traffic data entity.
 */
@Entity
@Table(name = "ga4_traffic_data")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Ga4TrafficData {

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

    @Column(length = 255)
    private String source;

    @Column(length = 100)
    private String medium;

    @Column(name = "page_path", columnDefinition = "TEXT")
    private String pagePath;

    @Column(length = 10)
    private String country;

    @Column(name = "device_category", length = 50)
    private String deviceCategory;

    // Metrics
    @Column
    @Builder.Default
    private Integer sessions = 0;

    @Column
    @Builder.Default
    private Integer users = 0;

    @Column(name = "new_users")
    @Builder.Default
    private Integer newUsers = 0;

    @Column
    @Builder.Default
    private Integer pageviews = 0;

    @Column(name = "avg_session_duration", precision = 10, scale = 2)
    private BigDecimal avgSessionDuration;

    @Column(name = "bounce_rate", precision = 5, scale = 4)
    private BigDecimal bounceRate;

    @Column(name = "pages_per_session", precision = 5, scale = 2)
    private BigDecimal pagesPerSession;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;
}
