package com.growlyt.module.sales.entity;

import com.growlyt.module.organization.entity.Organization;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Lead import tracking entity.
 */
@Entity
@Table(name = "lead_imports")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeadImport {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    // Import Info
    @Column(name = "file_name", length = 500)
    private String fileName;

    @Column(name = "file_url", columnDefinition = "TEXT")
    private String fileUrl;

    @Column(nullable = false)
    private String source;

    // Mapping
    @Type(JsonType.class)
    @Column(name = "column_mapping", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, String> columnMapping = Map.of();

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> options = Map.of();

    // Progress
    @Column
    @Builder.Default
    private String status = "PENDING";

    @Column(name = "total_rows")
    @Builder.Default
    private Integer totalRows = 0;

    @Column(name = "processed_rows")
    @Builder.Default
    private Integer processedRows = 0;

    @Column(name = "valid_rows")
    @Builder.Default
    private Integer validRows = 0;

    @Column(name = "invalid_rows")
    @Builder.Default
    private Integer invalidRows = 0;

    @Column(name = "duplicate_rows")
    @Builder.Default
    private Integer duplicateRows = 0;

    // Errors
    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> errors = new ArrayList<>();

    // Timing
    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    // Business methods

    public ImportStatus getStatusEnum() {
        try {
            return ImportStatus.valueOf(status);
        } catch (Exception e) {
            return ImportStatus.PENDING;
        }
    }

    public void start() {
        this.status = ImportStatus.PROCESSING.name();
        this.startedAt = Instant.now();
    }

    public void complete() {
        this.status = ImportStatus.COMPLETED.name();
        this.completedAt = Instant.now();
    }

    public void fail(String errorMessage) {
        this.status = ImportStatus.FAILED.name();
        this.completedAt = Instant.now();
        addError(0, errorMessage);
    }

    public void incrementProcessed() {
        this.processedRows = (this.processedRows != null ? this.processedRows : 0) + 1;
    }

    public void incrementValid() {
        this.validRows = (this.validRows != null ? this.validRows : 0) + 1;
    }

    public void incrementInvalid() {
        this.invalidRows = (this.invalidRows != null ? this.invalidRows : 0) + 1;
    }

    public void incrementDuplicate() {
        this.duplicateRows = (this.duplicateRows != null ? this.duplicateRows : 0) + 1;
    }

    public void addError(int row, String message) {
        if (this.errors == null) {
            this.errors = new ArrayList<>();
        }
        this.errors.add(Map.of("row", row, "message", message));
    }

    public int getProgress() {
        if (totalRows == null || totalRows == 0) {
            return 0;
        }
        return (processedRows * 100) / totalRows;
    }

    public long getEstimatedTimeRemainingSeconds() {
        if (startedAt == null || processedRows == null || processedRows == 0) {
            return 0;
        }
        long elapsedSeconds = java.time.Duration.between(startedAt, Instant.now()).getSeconds();
        double ratePerSecond = (double) processedRows / elapsedSeconds;
        int remaining = totalRows - processedRows;
        return (long) (remaining / ratePerSecond);
    }
}
