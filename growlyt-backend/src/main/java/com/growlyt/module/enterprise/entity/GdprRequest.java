package com.growlyt.module.enterprise.entity;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.user.entity.User;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.UUID;

/**
 * GDPR data subject request entity.
 */
@Entity
@Table(name = "gdpr_requests")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GdprRequest {

    public enum RequestType {
        EXPORT, DELETE, RECTIFY, RESTRICT
    }

    public enum RequestStatus {
        PENDING, IN_PROGRESS, COMPLETED, REJECTED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Column(name = "request_type", nullable = false, length = 30)
    private String requestType;

    @Column(name = "subject_email", nullable = false)
    private String subjectEmail;

    @Column(name = "subject_name")
    private String subjectName;

    @Column(length = 30)
    @Builder.Default
    private String status = "pending";

    @Column(name = "requested_at")
    @Builder.Default
    private Instant requestedAt = Instant.now();

    @Column(name = "due_date", nullable = false)
    private Instant dueDate;

    @Column(name = "completed_at")
    private Instant completedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "completed_by")
    private User completedBy;

    @Column(name = "result_file_url", length = 500)
    private String resultFileUrl;

    @Column(columnDefinition = "text")
    private String notes;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = Map.of();

    @PrePersist
    protected void onCreate() {
        if (dueDate == null) {
            dueDate = Instant.now().plus(30, ChronoUnit.DAYS);
        }
    }

    /**
     * Check if request is overdue.
     */
    public boolean isOverdue() {
        return "pending".equals(status) && Instant.now().isAfter(dueDate);
    }

    /**
     * Get days remaining until due date.
     */
    public long getDaysRemaining() {
        return ChronoUnit.DAYS.between(Instant.now(), dueDate);
    }

    /**
     * Mark request as in progress.
     */
    public void startProcessing() {
        this.status = "in_progress";
    }

    /**
     * Complete the request.
     */
    public void complete(User user, String resultUrl) {
        this.status = "completed";
        this.completedAt = Instant.now();
        this.completedBy = user;
        this.resultFileUrl = resultUrl;
    }

    /**
     * Reject the request.
     */
    public void reject(User user, String reason) {
        this.status = "rejected";
        this.completedAt = Instant.now();
        this.completedBy = user;
        this.notes = reason;
    }

    /**
     * Check if this is an export request.
     */
    public boolean isExportRequest() {
        return "export".equalsIgnoreCase(requestType);
    }

    /**
     * Check if this is a deletion request.
     */
    public boolean isDeletionRequest() {
        return "delete".equalsIgnoreCase(requestType);
    }
}
