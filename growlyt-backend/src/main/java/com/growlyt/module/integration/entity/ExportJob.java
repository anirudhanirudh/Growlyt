package com.growlyt.module.integration.entity;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.user.entity.User;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * Entity representing a data export job.
 */
@Entity
@Table(name = "export_jobs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExportJob {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Column(name = "export_type", nullable = false, length = 50)
    private String exportType;

    @Column(nullable = false, length = 20)
    private String format;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> filters = new HashMap<>();

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private List<String> fields = new ArrayList<>();

    @Column(length = 30)
    @Builder.Default
    private String status = "pending";

    @Column(name = "total_records")
    private Integer totalRecords;

    @Column(name = "file_url", length = 500)
    private String fileUrl;

    @Column(name = "file_size")
    private Integer fileSize;

    @Column(name = "file_name", length = 255)
    private String fileName;

    @Column(name = "expires_at")
    private Instant expiresAt;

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
     * Start processing the export.
     */
    public void start() {
        this.status = "processing";
        this.startedAt = Instant.now();
    }

    /**
     * Complete the export successfully.
     */
    public void complete(String fileUrl, int fileSize, String fileName, int totalRecords) {
        this.status = "completed";
        this.fileUrl = fileUrl;
        this.fileSize = fileSize;
        this.fileName = fileName;
        this.totalRecords = totalRecords;
        this.completedAt = Instant.now();
        // Expire in 7 days by default
        this.expiresAt = Instant.now().plus(7, ChronoUnit.DAYS);
    }

    /**
     * Mark the export as failed.
     */
    public void fail(String errorMessage) {
        this.status = "failed";
        this.completedAt = Instant.now();
    }

    /**
     * Check if the export file has expired.
     */
    public boolean isExpired() {
        return expiresAt != null && Instant.now().isAfter(expiresAt);
    }

    /**
     * Check if the export is ready for download.
     */
    public boolean isReadyForDownload() {
        return "completed".equals(status) && fileUrl != null && !isExpired();
    }

    /**
     * Get human-readable file size.
     */
    public String getFormattedFileSize() {
        if (fileSize == null) {
            return "Unknown";
        }
        if (fileSize < 1024) {
            return fileSize + " B";
        } else if (fileSize < 1024 * 1024) {
            return String.format("%.1f KB", fileSize / 1024.0);
        } else {
            return String.format("%.1f MB", fileSize / (1024.0 * 1024));
        }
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
