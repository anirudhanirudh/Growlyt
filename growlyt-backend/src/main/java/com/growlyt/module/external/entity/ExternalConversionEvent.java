package com.growlyt.module.external.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Entity for External Conversion Events (BE-352).
 * Tracks conversion events occurring on external sites.
 */
@Entity
@Table(name = "external_conversion_events")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExternalConversionEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "external_site_id", nullable = false)
    private UUID externalSiteId;

    @Column(name = "event_type", nullable = false, length = 100)
    private String eventType;

    @Column(name = "event_name", length = 255)
    private String eventName;

    @Column(name = "page_url", length = 2000)
    private String pageUrl;

    @Column(name = "visitor_id", length = 255)
    private String visitorId;

    @Column(name = "session_id", length = 255)
    private String sessionId;

    @Column(name = "conversion_value", precision = 12, scale = 2)
    private BigDecimal conversionValue;

    @Column(name = "currency", length = 10)
    @Builder.Default
    private String currency = "USD";

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = Map.of();

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;
}
