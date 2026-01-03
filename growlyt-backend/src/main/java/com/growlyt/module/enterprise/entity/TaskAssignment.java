package com.growlyt.module.enterprise.entity;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

/**
 * Task assignment entity for team collaboration.
 */
@Entity
@Table(name = "task_assignments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaskAssignment {

    public enum Priority {
        LOW, MEDIUM, HIGH, URGENT
    }

    public enum Status {
        PENDING, IN_PROGRESS, COMPLETED, CANCELLED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "text")
    private String description;

    @Column(name = "resource_type", length = 50)
    private String resourceType;

    @Column(name = "resource_id")
    private UUID resourceId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to", nullable = false)
    private User assignedTo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_by", nullable = false)
    private User assignedBy;

    @Column(name = "due_date")
    private Instant dueDate;

    @Column(length = 20)
    @Builder.Default
    private String priority = "medium";

    @Column(length = 30)
    @Builder.Default
    private String status = "pending";

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    /**
     * Start working on the task.
     */
    public void startProgress() {
        this.status = "in_progress";
    }

    /**
     * Complete the task.
     */
    public void complete() {
        this.status = "completed";
        this.completedAt = Instant.now();
    }

    /**
     * Cancel the task.
     */
    public void cancel() {
        this.status = "cancelled";
    }

    /**
     * Check if task is overdue.
     */
    public boolean isOverdue() {
        return dueDate != null &&
               !"completed".equals(status) &&
               !"cancelled".equals(status) &&
               Instant.now().isAfter(dueDate);
    }

    /**
     * Check if task is completed.
     */
    public boolean isCompleted() {
        return "completed".equals(status);
    }

    /**
     * Check if task is assigned to user.
     */
    public boolean isAssignedTo(UUID userId) {
        return assignedTo != null && assignedTo.getId().equals(userId);
    }
}
