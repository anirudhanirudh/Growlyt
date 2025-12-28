package com.growlyt.module.cro.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

/**
 * Raw heatmap event before aggregation.
 */
@Entity
@Table(name = "heatmap_events")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HeatmapEvent {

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

    @Column(name = "visitor_id", nullable = false)
    private String visitorId;

    @Column(name = "session_id")
    private String sessionId;

    @Column(name = "event_type", nullable = false)
    private String eventType;

    @Column(name = "x_position")
    private Integer xPosition;

    @Column(name = "y_position")
    private Integer yPosition;

    @Column(name = "viewport_width")
    private Integer viewportWidth;

    @Column(name = "viewport_height")
    private Integer viewportHeight;

    @Column(name = "page_height")
    private Integer pageHeight;

    @Column(name = "element_selector")
    private String elementSelector;

    @Enumerated(EnumType.STRING)
    @Column(name = "device_type")
    @Builder.Default
    private DeviceType deviceType = DeviceType.DESKTOP;

    @Column(name = "created_at")
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}
