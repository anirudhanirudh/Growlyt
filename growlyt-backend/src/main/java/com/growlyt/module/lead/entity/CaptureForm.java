package com.growlyt.module.lead.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.*;

/**
 * Lead capture form entity.
 */
@Entity
@Table(name = "capture_forms")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CaptureForm {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "website_id")
    private UUID websiteId;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "form_type")
    @Builder.Default
    private FormType formType = FormType.CONTACT;

    private String description;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> fields = new ArrayList<>();

    @Column(name = "submit_button_text")
    @Builder.Default
    private String submitButtonText = "Submit";

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> settings = new HashMap<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> styling = new HashMap<>();

    @Column(name = "lead_magnet_id")
    private UUID leadMagnetId;

    @Column(name = "lead_magnet_url")
    private String leadMagnetUrl;

    @Column(name = "auto_assign_to")
    private UUID autoAssignTo;

    @Column(name = "nurture_sequence_id")
    private UUID nurtureSequenceId;

    @Column(name = "tags_to_add", columnDefinition = "text[]")
    @JdbcTypeCode(SqlTypes.ARRAY)
    @Builder.Default
    private List<String> tagsToAdd = new ArrayList<>();

    @Column(name = "notify_emails", columnDefinition = "text[]")
    @JdbcTypeCode(SqlTypes.ARRAY)
    @Builder.Default
    private List<String> notifyEmails = new ArrayList<>();

    @Column(name = "notify_slack_webhook")
    private String notifySlackWebhook;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "submission_count")
    @Builder.Default
    private Integer submissionCount = 0;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * Increment submission count.
     */
    public void incrementSubmissionCount() {
        this.submissionCount = (this.submissionCount != null ? this.submissionCount : 0) + 1;
    }
}
