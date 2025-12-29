package com.growlyt.module.integration.entity;

import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Entity representing an integration sync operation log.
 */
@Entity
@Table(name = "integration_sync_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IntegrationSyncLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "integration_id", nullable = false)
    private Integration integration;

    @Column(name = "sync_type", nullable = false, length = 30)
    private String syncType;

    @Column(nullable = false, length = 20)
    private String direction;

    @Column(nullable = false, length = 30)
    private String status;

    @Column(name = "started_at")
    @Builder.Default
    private Instant startedAt = Instant.now();

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "records_processed")
    @Builder.Default
    private Integer recordsProcessed = 0;

    @Column(name = "records_created")
    @Builder.Default
    private Integer recordsCreated = 0;

    @Column(name = "records_updated")
    @Builder.Default
    private Integer recordsUpdated = 0;

    @Column(name = "records_failed")
    @Builder.Default
    private Integer recordsFailed = 0;

    @Type(JsonType.class)
    @Column(name = "error_details", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> errorDetails = new ArrayList<>();

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = new HashMap<>();

    /**
     * Mark the sync as completed successfully.
     */
    public void complete() {
        this.status = "completed";
        this.completedAt = Instant.now();
    }

    /**
     * Mark the sync as failed.
     */
    public void fail(String errorMessage) {
        this.status = "failed";
        this.completedAt = Instant.now();
        if (errorDetails == null) {
            errorDetails = new ArrayList<>();
        }
        errorDetails.add(Map.of("message", errorMessage, "timestamp", Instant.now().toString()));
    }

    /**
     * Get the duration of the sync in milliseconds.
     */
    public Long getDurationMs() {
        if (startedAt == null || completedAt == null) {
            return null;
        }
        return completedAt.toEpochMilli() - startedAt.toEpochMilli();
    }
}
