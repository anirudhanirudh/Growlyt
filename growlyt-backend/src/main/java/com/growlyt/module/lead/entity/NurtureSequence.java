package com.growlyt.module.lead.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.*;

/**
 * Nurture sequence entity.
 */
@Entity
@Table(name = "nurture_sequences")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NurtureSequence {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(nullable = false)
    private String name;

    private String description;

    private String goal;

    @Enumerated(EnumType.STRING)
    @Column(name = "trigger_type", nullable = false)
    @Builder.Default
    private TriggerType triggerType = TriggerType.MANUAL;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "trigger_conditions", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> triggerConditions = new HashMap<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "send_window", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> sendWindow = new HashMap<>();

    @Builder.Default
    private String timezone = "UTC";

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "exit_conditions", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> exitConditions = new ArrayList<>();

    @Column(name = "from_name")
    private String fromName;

    @Column(name = "from_email")
    private String fromEmail;

    @Column(name = "reply_to_email")
    private String replyToEmail;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = false;

    @Column(name = "step_count")
    @Builder.Default
    private Integer stepCount = 0;

    @Column(name = "enrolled_count")
    @Builder.Default
    private Integer enrolledCount = 0;

    @Column(name = "completed_count")
    @Builder.Default
    private Integer completedCount = 0;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @OneToMany(mappedBy = "sequenceId", fetch = FetchType.LAZY)
    @OrderBy("stepNumber ASC")
    private List<NurtureStep> steps;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
        initializeDefaultSendWindow();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    private void initializeDefaultSendWindow() {
        if (sendWindow == null || sendWindow.isEmpty()) {
            sendWindow = new HashMap<>();
            sendWindow.put("days", Arrays.asList("monday", "tuesday", "wednesday", "thursday", "friday"));
            Map<String, Integer> hours = new HashMap<>();
            hours.put("start", 9);
            hours.put("end", 17);
            sendWindow.put("hours", hours);
        }
    }

    /**
     * Increment enrolled count.
     */
    public void incrementEnrolledCount() {
        this.enrolledCount = (this.enrolledCount != null ? this.enrolledCount : 0) + 1;
    }

    /**
     * Increment completed count.
     */
    public void incrementCompletedCount() {
        this.completedCount = (this.completedCount != null ? this.completedCount : 0) + 1;
    }
}
