package com.growlyt.module.reporting.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Scheduled report delivery configurations.
 */
@Entity
@Table(name = "scheduled_reports")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScheduledReport {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "report_id", nullable = false)
    private UUID reportId;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "schedule_type", nullable = false, length = 30)
    @Enumerated(EnumType.STRING)
    private ScheduleType scheduleType;

    @Column(name = "schedule_day")
    private Integer scheduleDay;

    @Column(name = "schedule_time")
    @Builder.Default
    private LocalTime scheduleTime = LocalTime.of(9, 0);

    @Column(name = "timezone", length = 50)
    @Builder.Default
    private String timezone = "UTC";

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "recipients", columnDefinition = "jsonb", nullable = false)
    @Builder.Default
    private List<Map<String, String>> recipients = List.of();

    @Column(name = "delivery_format", length = 20)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private DeliveryFormat deliveryFormat = DeliveryFormat.PDF;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "last_sent_at")
    private Instant lastSentAt;

    @Column(name = "next_send_at")
    private Instant nextSendAt;

    @Column(name = "retry_count")
    @Builder.Default
    private Integer retryCount = 0;

    @Column(name = "max_retries")
    @Builder.Default
    private Integer maxRetries = 3;

    @Column(name = "created_at")
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = Instant.now();
    }
}
