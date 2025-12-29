package com.growlyt.module.integration.entity;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.user.entity.User;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.*;

/**
 * Entity representing a data import job.
 */
@Entity
@Table(name = "import_jobs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ImportJob {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Column(name = "import_type", nullable = false, length = 50)
    private String importType;

    @Column(name = "source_type", nullable = false, length = 30)
    private String sourceType;

    @Type(JsonType.class)
    @Column(name = "source_details", columnDefinition = "jsonb")
    private Map<String, Object> sourceDetails;

    @Column(name = "file_name", length = 255)
    private String fileName;

    @Column(name = "file_size")
    private Integer fileSize;

    @Column(name = "file_url", length = 500)
    private String fileUrl;

    @Column(length = 30)
    @Builder.Default
    private String status = "pending";

    @Column(name = "total_records")
    private Integer totalRecords;

    @Column(name = "processed_records")
    @Builder.Default
    private Integer processedRecords = 0;

    @Column(name = "successful_records")
    @Builder.Default
    private Integer successfulRecords = 0;

    @Column(name = "failed_records")
    @Builder.Default
    private Integer failedRecords = 0;

    @Type(JsonType.class)
    @Column(name = "error_log", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> errorLog = new ArrayList<>();

    @Type(JsonType.class)
    @Column(name = "field_mapping", columnDefinition = "jsonb")
    private Map<String, String> fieldMapping;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> options = new HashMap<>();

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    /**
     * Start processing the import.
     */
    public void start() {
        this.status = "processing";
        this.startedAt = Instant.now();
    }

    /**
     * Complete the import successfully.
     */
    public void complete() {
        this.status = "completed";
        this.completedAt = Instant.now();
    }

    /**
     * Mark the import as failed.
     */
    public void fail(String errorMessage) {
        this.status = "failed";
        this.completedAt = Instant.now();
        addError(-1, errorMessage, null);
    }

    /**
     * Add an error for a specific row.
     */
    public void addError(int row, String error, Object value) {
        if (errorLog == null) {
            errorLog = new ArrayList<>();
        }
        Map<String, Object> errorEntry = new HashMap<>();
        errorEntry.put("row", row);
        errorEntry.put("error", error);
        if (value != null) {
            errorEntry.put("value", value);
        }
        errorEntry.put("timestamp", Instant.now().toString());
        errorLog.add(errorEntry);
    }

    /**
     * Update progress.
     */
    public void updateProgress(int processed, int successful, int failed) {
        this.processedRecords = processed;
        this.successfulRecords = successful;
        this.failedRecords = failed;
    }

    /**
     * Get progress percentage.
     */
    public int getProgressPercentage() {
        if (totalRecords == null || totalRecords == 0) {
            return 0;
        }
        return Math.min(100, (processedRecords * 100) / totalRecords);
    }

    /**
     * Get duration in milliseconds.
     */
    public Long getDurationMs() {
        if (startedAt == null) {
            return null;
        }
        Instant end = completedAt != null ? completedAt : Instant.now();
        return end.toEpochMilli() - startedAt.toEpochMilli();
    }
}
