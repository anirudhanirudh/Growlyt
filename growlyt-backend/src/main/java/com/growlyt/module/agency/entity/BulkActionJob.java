package com.growlyt.module.agency.entity;

import com.growlyt.module.user.entity.User;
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
 * BulkActionJob entity for tracking bulk operations.
 */
@Entity
@Table(name = "bulk_action_jobs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BulkActionJob {

    public enum ActionType {
        APPLY_TEMPLATE("apply_template"),
        RUN_SEO_AUDIT("run_seo_audit"),
        GENERATE_REPORTS("generate_reports"),
        UPDATE_PLAN("update_plan"),
        PAUSE_CLIENTS("pause_clients"),
        RESUME_CLIENTS("resume_clients"),
        SEND_NOTIFICATION("send_notification"),
        EXPORT_DATA("export_data");

        private final String value;

        ActionType(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        public static ActionType fromValue(String value) {
            for (ActionType type : values()) {
                if (type.value.equals(value)) {
                    return type;
                }
            }
            throw new IllegalArgumentException("Unknown action type: " + value);
        }
    }

    public enum Status {
        PENDING("pending"),
        PROCESSING("processing"),
        COMPLETED("completed"),
        FAILED("failed"),
        CANCELLED("cancelled");

        private final String value;

        Status(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        public static Status fromValue(String value) {
            for (Status status : values()) {
                if (status.value.equals(value)) {
                    return status;
                }
            }
            throw new IllegalArgumentException("Unknown status: " + value);
        }
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agency_id", nullable = false)
    private Agency agency;

    @Column(name = "action_type", nullable = false, length = 50)
    private String actionType;

    @Type(JsonType.class)
    @Column(name = "client_ids", columnDefinition = "uuid[]", nullable = false)
    private List<UUID> clientIds;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> parameters = new HashMap<>();

    @Column(length = 30)
    @Builder.Default
    private String status = "pending";

    @Column(name = "progress_current")
    @Builder.Default
    private Integer progressCurrent = 0;

    @Column(name = "progress_total", nullable = false)
    private Integer progressTotal;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> results = new ArrayList<>();

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    /**
     * Get action type as enum.
     */
    public ActionType getActionTypeEnum() {
        return ActionType.fromValue(actionType);
    }

    /**
     * Set action type from enum.
     */
    public void setActionTypeEnum(ActionType type) {
        this.actionType = type.getValue();
    }

    /**
     * Get status as enum.
     */
    public Status getStatusEnum() {
        return Status.fromValue(status);
    }

    /**
     * Set status from enum.
     */
    public void setStatusEnum(Status statusEnum) {
        this.status = statusEnum.getValue();
    }

    /**
     * Start processing.
     */
    public void startProcessing() {
        this.status = Status.PROCESSING.getValue();
        this.startedAt = Instant.now();
    }

    /**
     * Mark as completed.
     */
    public void complete() {
        this.status = Status.COMPLETED.getValue();
        this.completedAt = Instant.now();
    }

    /**
     * Mark as failed.
     */
    public void fail(String errorMessage) {
        this.status = Status.FAILED.getValue();
        this.errorMessage = errorMessage;
        this.completedAt = Instant.now();
    }

    /**
     * Cancel the job.
     */
    public void cancel() {
        this.status = Status.CANCELLED.getValue();
        this.completedAt = Instant.now();
    }

    /**
     * Add a result for a client.
     */
    public void addResult(UUID clientId, boolean success, String message) {
        Map<String, Object> result = new HashMap<>();
        result.put("clientId", clientId.toString());
        result.put("success", success);
        result.put("message", message);
        result.put("timestamp", Instant.now().toString());
        this.results.add(result);
        this.progressCurrent++;
    }

    /**
     * Get progress percentage.
     */
    public int getProgressPercentage() {
        if (progressTotal == 0) {
            return 0;
        }
        return (int) ((progressCurrent * 100.0) / progressTotal);
    }

    /**
     * Check if job is still running.
     */
    public boolean isRunning() {
        return "pending".equals(status) || "processing".equals(status);
    }

    /**
     * Get count of successful results.
     */
    public long getSuccessCount() {
        return results.stream()
                .filter(r -> Boolean.TRUE.equals(r.get("success")))
                .count();
    }

    /**
     * Get count of failed results.
     */
    public long getFailureCount() {
        return results.stream()
                .filter(r -> Boolean.FALSE.equals(r.get("success")))
                .count();
    }
}
