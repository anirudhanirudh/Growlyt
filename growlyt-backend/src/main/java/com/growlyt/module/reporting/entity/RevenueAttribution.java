package com.growlyt.module.reporting.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Revenue attribution to content with multiple attribution models.
 */
@Entity
@Table(name = "revenue_attribution")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RevenueAttribution {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "lead_id")
    private UUID leadId;

    @Column(name = "deal_id")
    private String dealId;

    @Column(name = "deal_value", nullable = false, precision = 12, scale = 2)
    private BigDecimal dealValue;

    @Column(name = "deal_closed_at")
    private Instant dealClosedAt;

    @Column(name = "attribution_model", length = 30)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private AttributionModel attributionModel = AttributionModel.FIRST_TOUCH;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "touchpoints", columnDefinition = "jsonb", nullable = false)
    @Builder.Default
    private List<Map<String, Object>> touchpoints = List.of();

    @Column(name = "first_touch_content_id")
    private UUID firstTouchContentId;

    @Column(name = "last_touch_content_id")
    private UUID lastTouchContentId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "attributed_content", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> attributedContent = List.of();

    @Column(name = "created_at")
    @Builder.Default
    private Instant createdAt = Instant.now();
}
