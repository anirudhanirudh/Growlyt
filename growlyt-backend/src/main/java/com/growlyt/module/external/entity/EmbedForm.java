package com.growlyt.module.external.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Embeddable lead capture forms for external websites.
 */
@Entity
@Table(name = "embed_forms")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmbedForm {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "external_site_id")
    private UUID externalSiteId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "form_type", length = 50)
    @Builder.Default
    private String formType = "LEAD_CAPTURE"; // LEAD_CAPTURE, NEWSLETTER, CONTACT, SURVEY

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "fields", columnDefinition = "jsonb", nullable = false)
    @Builder.Default
    private List<Map<String, Object>> fields = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "styling", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> styling = Map.of();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "settings", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> settings = Map.of();

    @Column(name = "embed_code", columnDefinition = "TEXT")
    private String embedCode;

    @Column(name = "embed_script_url", columnDefinition = "TEXT")
    private String embedScriptUrl;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "allowed_domains", columnDefinition = "text[]")
    @Builder.Default
    private List<String> allowedDomains = new ArrayList<>();

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "submission_count")
    @Builder.Default
    private Integer submissionCount = 0;

    @Column(name = "view_count")
    @Builder.Default
    private Integer viewCount = 0;

    @Column(name = "conversion_rate", precision = 5, scale = 2)
    private BigDecimal conversionRate;

    @Column(name = "webhook_url", columnDefinition = "TEXT")
    private String webhookUrl;

    @Column(name = "crm_integration_id")
    private UUID crmIntegrationId;

    @Column(name = "email_notification")
    @Builder.Default
    private Boolean emailNotification = true;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "notification_emails", columnDefinition = "text[]")
    @Builder.Default
    private List<String> notificationEmails = new ArrayList<>();

    @Column(name = "success_message", columnDefinition = "TEXT")
    @Builder.Default
    private String successMessage = "Thank you for your submission!";

    @Column(name = "redirect_url", columnDefinition = "TEXT")
    private String redirectUrl;

    // Lead Management Integration (BE-350)
    @Column(name = "nurture_sequence_id")
    private UUID nurtureSequenceId;

    @Column(name = "scoring_bonus")
    @Builder.Default
    private Integer scoringBonus = 10;

    @Column(name = "created_at")
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @Column(name = "created_by")
    private UUID createdBy;

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
        if (viewCount > 0) {
            this.conversionRate = BigDecimal.valueOf((double) submissionCount / viewCount * 100)
                    .setScale(2, java.math.RoundingMode.HALF_UP);
        }
    }

    /**
     * Form types.
     */
    public enum FormType {
        LEAD_CAPTURE, NEWSLETTER, CONTACT, SURVEY
    }
}
