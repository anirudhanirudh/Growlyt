package com.growlyt.module.lead.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.*;

/**
 * Lead entity representing a potential customer.
 */
@Entity
@Table(name = "leads", uniqueConstraints = {
    @UniqueConstraint(name = "uk_leads_org_email", columnNames = {"organization_id", "email"})
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Lead {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    // Contact Info
    @Column(nullable = false)
    private String email;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    private String phone;

    private String company;

    @Column(name = "job_title")
    private String jobTitle;

    // Location
    private String city;

    private String state;

    private String country;

    private String timezone;

    // Source Attribution
    @Enumerated(EnumType.STRING)
    @Column(name = "source_type")
    private LeadSourceType sourceType;

    @Column(name = "source_detail")
    private String sourceDetail;

    @Column(name = "source_url")
    private String sourceUrl;

    @Column(name = "utm_source")
    private String utmSource;

    @Column(name = "utm_medium")
    private String utmMedium;

    @Column(name = "utm_campaign")
    private String utmCampaign;

    @Column(name = "utm_content")
    private String utmContent;

    @Column(name = "utm_term")
    private String utmTerm;

    @Column(name = "referrer_url")
    private String referrerUrl;

    // First Touch
    @Column(name = "first_page_url")
    private String firstPageUrl;

    @Column(name = "first_form_id")
    private UUID firstFormId;

    @Column(name = "landing_page_id")
    private UUID landingPageId;

    // Scoring
    @Builder.Default
    private Integer score = 0;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private LeadTemperature temperature = LeadTemperature.COLD;

    @Column(name = "fit_score")
    @Builder.Default
    private Integer fitScore = 0;

    @Column(name = "engagement_score")
    @Builder.Default
    private Integer engagementScore = 0;

    // Status
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private LeadStatus status = LeadStatus.NEW;

    @Column(name = "status_changed_at")
    private Instant statusChangedAt;

    // Assignment
    @Column(name = "assigned_to")
    private UUID assignedTo;

    @Column(name = "assigned_at")
    private Instant assignedAt;

    // CRM Sync
    @Column(name = "crm_id")
    private String crmId;

    @Column(name = "crm_type")
    private String crmType;

    @Column(name = "last_synced_at")
    private Instant lastSyncedAt;

    // Nurturing
    @Column(name = "nurture_sequence_id")
    private UUID nurtureSequenceId;

    @Column(name = "nurture_step")
    private Integer nurtureStep;

    @Enumerated(EnumType.STRING)
    @Column(name = "nurture_status")
    private NurtureStatus nurtureStatus;

    @Column(name = "nurture_enrolled_at")
    private Instant nurtureEnrolledAt;

    @Column(name = "nurture_next_step_at")
    private Instant nurtureNextStepAt;

    // Custom Fields
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "custom_fields", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> customFields = new HashMap<>();

    @Column(name = "tags", columnDefinition = "text[]")
    @JdbcTypeCode(SqlTypes.ARRAY)
    @Builder.Default
    private List<String> tags = new ArrayList<>();

    // Timestamps
    @Column(name = "last_activity_at")
    private Instant lastActivityAt;

    @Column(name = "converted_at")
    private Instant convertedAt;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
        if (sourceType == null) {
            sourceType = LeadSourceType.OTHER;
        }
        updateTemperature();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
        updateTemperature();
    }

    /**
     * Update temperature based on score.
     */
    public void updateTemperature() {
        this.temperature = LeadTemperature.fromScore(this.score != null ? this.score : 0);
    }

    /**
     * Get full name.
     */
    public String getFullName() {
        if (firstName == null && lastName == null) {
            return email;
        }
        StringBuilder sb = new StringBuilder();
        if (firstName != null) {
            sb.append(firstName);
        }
        if (lastName != null) {
            if (sb.length() > 0) sb.append(" ");
            sb.append(lastName);
        }
        return sb.toString();
    }

    /**
     * Add a tag if not already present.
     */
    public void addTag(String tag) {
        if (tags == null) {
            tags = new ArrayList<>();
        }
        if (!tags.contains(tag)) {
            tags.add(tag);
        }
    }

    /**
     * Remove a tag.
     */
    public void removeTag(String tag) {
        if (tags != null) {
            tags.remove(tag);
        }
    }

    /**
     * Update the score and recalculate temperature.
     */
    public void updateScore(int delta) {
        this.score = Math.max(0, (this.score != null ? this.score : 0) + delta);
        updateTemperature();
    }
}
