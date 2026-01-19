package com.growlyt.module.sales.entity;

import com.growlyt.module.lead.entity.Lead;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.user.entity.User;
import io.hypersistence.utils.hibernate.type.array.ListArrayType;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Sales lead entity for the AI Sales Engine.
 * Extends basic lead functionality with validation, enrichment, and scoring.
 */
@Entity
@Table(name = "sales_leads")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalesLead {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "base_lead_id")
    private Lead baseLead;

    // Contact Info
    @Column(nullable = false)
    private String email;

    @Column
    private String phone;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Column
    private String company;

    @Column(name = "job_title")
    private String jobTitle;

    // Validation
    @Column(name = "email_validation")
    @Builder.Default
    private String emailValidation = "PENDING";

    @Type(JsonType.class)
    @Column(name = "email_validation_details", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> emailValidationDetails = Map.of();

    @Column(name = "phone_validation")
    @Builder.Default
    private String phoneValidation = "PENDING";

    @Type(JsonType.class)
    @Column(name = "phone_validation_details", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> phoneValidationDetails = Map.of();

    @Column(name = "phone_type")
    private String phoneType;

    // Enrichment
    @Column(name = "enrichment_status")
    @Builder.Default
    private String enrichmentStatus = "PENDING";

    @Type(JsonType.class)
    @Column(name = "enriched_data", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> enrichedData = Map.of();

    @Column(name = "company_size")
    private String companySize;

    @Column(name = "company_revenue")
    private String companyRevenue;

    @Column(name = "company_industry")
    private String companyIndustry;

    @Column(name = "linkedin_url", columnDefinition = "TEXT")
    private String linkedinUrl;

    @Column(name = "decision_maker_score")
    private Integer decisionMakerScore;

    // Scoring
    @Column(name = "fit_score")
    @Builder.Default
    private Integer fitScore = 0;

    @Column(name = "intent_score")
    @Builder.Default
    private Integer intentScore = 0;

    @Column(name = "timing_score")
    @Builder.Default
    private Integer timingScore = 0;

    @Column(name = "total_score")
    @Builder.Default
    private Integer totalScore = 0;

    @Column
    @Builder.Default
    private String priority = "COLD";

    // Conversion Prediction
    @Column(name = "conversion_probability", precision = 5, scale = 4)
    private BigDecimal conversionProbability;

    @Column(name = "predicted_deal_value", precision = 12, scale = 2)
    private BigDecimal predictedDealValue;

    @Column(name = "best_contact_time")
    private String bestContactTime;

    @Column(name = "best_contact_channel")
    private String bestContactChannel;

    // Status
    @Column
    @Builder.Default
    private String status = "NEW";

    @Column(name = "status_changed_at")
    private Instant statusChangedAt;

    // Outreach Tracking
    @Column(name = "call_attempts")
    @Builder.Default
    private Integer callAttempts = 0;

    @Column(name = "email_attempts")
    @Builder.Default
    private Integer emailAttempts = 0;

    @Column(name = "sms_attempts")
    @Builder.Default
    private Integer smsAttempts = 0;

    @Column(name = "last_contacted_at")
    private Instant lastContactedAt;

    @Column(name = "next_contact_at")
    private Instant nextContactAt;

    // Assignment
    @Column(name = "assigned_agent_id")
    private UUID assignedAgentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_user_id")
    private User assignedUser;

    // Source
    @Column
    private String source;

    @Type(JsonType.class)
    @Column(name = "source_details", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> sourceDetails = Map.of();

    // Custom Fields
    @Type(JsonType.class)
    @Column(name = "custom_fields", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> customFields = Map.of();

    @Column(columnDefinition = "TEXT[]")
    @Type(ListArrayType.class)
    private List<String> tags;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    // Business methods

    public String getFullName() {
        if (firstName != null && lastName != null) {
            return firstName + " " + lastName;
        } else if (firstName != null) {
            return firstName;
        } else if (lastName != null) {
            return lastName;
        }
        return email;
    }

    public SalesLeadStatus getStatusEnum() {
        try {
            return SalesLeadStatus.valueOf(status);
        } catch (Exception e) {
            return SalesLeadStatus.NEW;
        }
    }

    public LeadPriority getPriorityEnum() {
        try {
            return LeadPriority.valueOf(priority);
        } catch (Exception e) {
            return LeadPriority.COLD;
        }
    }

    public ValidationStatus getEmailValidationEnum() {
        try {
            return ValidationStatus.valueOf(emailValidation);
        } catch (Exception e) {
            return ValidationStatus.PENDING;
        }
    }

    public ValidationStatus getPhoneValidationEnum() {
        try {
            return ValidationStatus.valueOf(phoneValidation);
        } catch (Exception e) {
            return ValidationStatus.PENDING;
        }
    }

    public void updateStatus(SalesLeadStatus newStatus) {
        this.status = newStatus.name();
        this.statusChangedAt = Instant.now();
    }

    public void calculateTotalScore() {
        this.totalScore = (fitScore != null ? fitScore : 0) +
                         (intentScore != null ? intentScore : 0) +
                         (timingScore != null ? timingScore : 0);
        this.totalScore = Math.min(100, this.totalScore / 3); // Average, capped at 100
        this.priority = LeadPriority.fromScore(this.totalScore).name();
    }

    public boolean isContactable() {
        return getStatusEnum().isContactable() &&
               (getEmailValidationEnum().isUsable() || getPhoneValidationEnum().isUsable());
    }

    public boolean hasValidEmail() {
        return email != null && getEmailValidationEnum() == ValidationStatus.VALID;
    }

    public boolean hasValidPhone() {
        return phone != null && getPhoneValidationEnum() == ValidationStatus.VALID;
    }

    public void incrementCallAttempts() {
        this.callAttempts = (this.callAttempts != null ? this.callAttempts : 0) + 1;
        this.lastContactedAt = Instant.now();
    }

    public void incrementEmailAttempts() {
        this.emailAttempts = (this.emailAttempts != null ? this.emailAttempts : 0) + 1;
        this.lastContactedAt = Instant.now();
    }
}
