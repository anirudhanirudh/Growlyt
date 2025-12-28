package com.growlyt.module.cro.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

/**
 * Aggregated heatmap data for a page.
 */
@Entity
@Table(name = "heatmap_data",
       uniqueConstraints = @UniqueConstraint(columnNames = {"website_id", "page_url_hash", "heatmap_type", "device_type", "date_bucket"}))
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HeatmapData {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "website_id", nullable = false)
    private UUID websiteId;

    @Column(name = "page_url", nullable = false)
    private String pageUrl;

    @Column(name = "page_url_hash", nullable = false)
    private String pageUrlHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "heatmap_type", nullable = false)
    private HeatmapType heatmapType;

    @Enumerated(EnumType.STRING)
    @Column(name = "device_type")
    @Builder.Default
    private DeviceType deviceType = DeviceType.DESKTOP;

    @Column(name = "date_bucket", nullable = false)
    private LocalDate dateBucket;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "data_points", columnDefinition = "jsonb", nullable = false)
    @Builder.Default
    private List<Map<String, Object>> dataPoints = new ArrayList<>();

    @Column(name = "total_sessions")
    @Builder.Default
    private Integer totalSessions = 0;

    @Column(name = "viewport_width")
    private Integer viewportWidth;

    @Column(name = "viewport_height")
    private Integer viewportHeight;

    @Column(name = "page_height")
    private Integer pageHeight;

    @Column(name = "created_at")
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}
