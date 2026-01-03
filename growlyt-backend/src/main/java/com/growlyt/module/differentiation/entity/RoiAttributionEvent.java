package com.growlyt.module.differentiation.entity;

import com.growlyt.module.lead.entity.Lead;
import com.growlyt.module.organization.entity.Organization;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * ROI attribution events for tracking content to revenue.
 */
@Entity
@Table(name = "roi_attribution_events")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoiAttributionEvent {

    public enum EventType {
        PAGEVIEW, LEAD_CAPTURE, CONVERSION, REVENUE
    }

    public enum AttributionModel {
        FIRST_TOUCH, LAST_TOUCH, LINEAR, TIME_DECAY
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "content_roi_id", nullable = false)
    private ContentRoi contentRoi;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Column(name = "event_type", nullable = false, length = 50)
    @Enumerated(EnumType.STRING)
    private EventType eventType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lead_id")
    private Lead lead;

    @Column(name = "session_id")
    private String sessionId;

    @Column(name = "attribution_model", length = 50)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private AttributionModel attributionModel = AttributionModel.FIRST_TOUCH;

    @Column(name = "attribution_weight", precision = 5, scale = 4)
    @Builder.Default
    private BigDecimal attributionWeight = BigDecimal.ONE;

    @Column(name = "attributed_value", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal attributedValue = BigDecimal.ZERO;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "event_data", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> eventData = Map.of();

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();
}
