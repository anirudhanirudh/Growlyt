package com.growlyt.module.external.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Leads captured from embed forms on external websites.
 */
@Entity
@Table(name = "external_leads")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExternalLead {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "external_site_id")
    private UUID externalSiteId;

    @Column(name = "embed_form_id")
    private UUID embedFormId;

    // Lead Information
    @Column(name = "email")
    private String email;

    @Column(name = "first_name", length = 100)
    private String firstName;

    @Column(name = "last_name", length = 100)
    private String lastName;

    @Column(name = "phone", length = 50)
    private String phone;

    @Column(name = "company")
    private String company;

    // Capture Details
    @Column(name = "source_url", columnDefinition = "TEXT")
    private String sourceUrl;

    @Column(name = "source_page", columnDefinition = "TEXT")
    private String sourcePage;

    @Column(name = "referrer", columnDefinition = "TEXT")
    private String referrer;

    @Column(name = "utm_source", length = 100)
    private String utmSource;

    @Column(name = "utm_medium", length = 100)
    private String utmMedium;

    @Column(name = "utm_campaign", length = 100)
    private String utmCampaign;

    // Form Data
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "form_data", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> formData = Map.of();

    // Tracking
    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "user_agent", columnDefinition = "TEXT")
    private String userAgent;

    @Column(name = "device_type", length = 50)
    private String deviceType;

    @Column(name = "country", length = 10)
    private String country;

    @Column(name = "city", length = 100)
    private String city;

    // Status
    @Column(name = "status", length = 50)
    @Builder.Default
    private String status = "NEW"; // NEW, CONTACTED, QUALIFIED, CONVERTED, LOST

    @Column(name = "score")
    private Integer score;

    // Sync
    @Column(name = "synced_to_crm")
    @Builder.Default
    private Boolean syncedToCrm = false;

    @Column(name = "crm_lead_id")
    private String crmLeadId;

    @Column(name = "synced_to_main_leads")
    @Builder.Default
    private Boolean syncedToMainLeads = false;

    @Column(name = "main_lead_id")
    private UUID mainLeadId;

    @Column(name = "created_at")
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
     * Lead status enum.
     */
    public enum Status {
        NEW, CONTACTED, QUALIFIED, CONVERTED, LOST
    }

    /**
     * Get full name.
     */
    public String getFullName() {
        if (firstName != null && lastName != null) {
            return firstName + " " + lastName;
        } else if (firstName != null) {
            return firstName;
        } else if (lastName != null) {
            return lastName;
        }
        return null;
    }
}
