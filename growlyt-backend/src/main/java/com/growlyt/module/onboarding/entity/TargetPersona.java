package com.growlyt.module.onboarding.entity;

import io.hypersistence.utils.hibernate.type.array.ListArrayType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Target persona representing an ideal customer profile.
 */
@Entity
@Table(name = "target_personas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TargetPersona {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_profile_id", nullable = false)
    private BusinessProfile businessProfile;

    // ========== Identity ==========

    @Column(nullable = false)
    private String name;

    @Column(name = "role_title")
    private String roleTitle;

    @Column(name = "avatar_url", columnDefinition = "TEXT")
    private String avatarUrl;

    // ========== Demographics ==========

    @Column(name = "age_range", length = 50)
    private String ageRange;

    @Column(length = 50)
    private String gender;

    @Column(name = "income_range", length = 100)
    private String incomeRange;

    @Column(name = "education_level", length = 100)
    private String educationLevel;

    @Column(name = "location_type", length = 100)
    private String locationType;

    // ========== Professional (B2B) ==========

    @Column(name = "company_size", length = 100)
    private String companySize;

    @Column(length = 255)
    private String industry;

    @Column(name = "decision_making_role", length = 100)
    private String decisionMakingRole;

    // ========== Psychographics ==========

    @Type(ListArrayType.class)
    @Column(columnDefinition = "TEXT[]")
    @Builder.Default
    private List<String> goals = new ArrayList<>();

    @Type(ListArrayType.class)
    @Column(name = "pain_points", columnDefinition = "TEXT[]")
    @Builder.Default
    private List<String> painPoints = new ArrayList<>();

    @Type(ListArrayType.class)
    @Column(columnDefinition = "TEXT[]")
    @Builder.Default
    private List<String> motivations = new ArrayList<>();

    @Type(ListArrayType.class)
    @Column(columnDefinition = "TEXT[]")
    @Builder.Default
    private List<String> objections = new ArrayList<>();

    // ========== Behavior ==========

    @Type(ListArrayType.class)
    @Column(name = "information_sources", columnDefinition = "TEXT[]")
    @Builder.Default
    private List<String> informationSources = new ArrayList<>();

    @Type(ListArrayType.class)
    @Column(name = "preferred_content_types", columnDefinition = "TEXT[]")
    @Builder.Default
    private List<String> preferredContentTypes = new ArrayList<>();

    @Column(name = "buying_journey_stage", length = 100)
    private String buyingJourneyStage;

    @Type(ListArrayType.class)
    @Column(name = "purchase_triggers", columnDefinition = "TEXT[]")
    @Builder.Default
    private List<String> purchaseTriggers = new ArrayList<>();

    // ========== Keywords & Topics ==========

    @Type(ListArrayType.class)
    @Column(name = "search_terms", columnDefinition = "TEXT[]")
    @Builder.Default
    private List<String> searchTerms = new ArrayList<>();

    @Type(ListArrayType.class)
    @Column(name = "topics_of_interest", columnDefinition = "TEXT[]")
    @Builder.Default
    private List<String> topicsOfInterest = new ArrayList<>();

    // ========== AI & Status ==========

    @Column(name = "ai_generated")
    @Builder.Default
    private Boolean aiGenerated = false;

    @Column(name = "ai_confidence_score", precision = 3, scale = 2)
    private BigDecimal aiConfidenceScore;

    @Column
    @Builder.Default
    private Integer priority = 1;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    // ========== Timestamps ==========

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

    // ========== Helper Methods ==========

    /**
     * Check if this is a primary persona.
     */
    public boolean isPrimary() {
        return priority != null && priority == 1;
    }

    /**
     * Check if this is a secondary persona.
     */
    public boolean isSecondary() {
        return priority != null && priority == 2;
    }

    /**
     * Get priority label.
     */
    public String getPriorityLabel() {
        if (priority == null) return "Unknown";
        return switch (priority) {
            case 1 -> "Primary";
            case 2 -> "Secondary";
            default -> "Tertiary";
        };
    }

    /**
     * Deactivate this persona.
     */
    public void deactivate() {
        this.isActive = false;
    }

    /**
     * Activate this persona.
     */
    public void activate() {
        this.isActive = true;
    }

    /**
     * Get the business profile ID.
     */
    public UUID getBusinessProfileId() {
        return businessProfile != null ? businessProfile.getId() : null;
    }

    /**
     * Get a summary description of the persona.
     */
    public String getSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append(name);
        if (roleTitle != null && !roleTitle.isBlank()) {
            sb.append(" - ").append(roleTitle);
        }
        if (ageRange != null && !ageRange.isBlank()) {
            sb.append(", ").append(ageRange);
        }
        return sb.toString();
    }
}
