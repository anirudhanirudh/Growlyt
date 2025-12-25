package com.growlyt.module.onboarding.entity;

import com.growlyt.module.organization.entity.Organization;
import io.hypersistence.utils.hibernate.type.array.ListArrayType;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.Type;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

/**
 * Business profile entity containing all information about an organization's business.
 */
@Entity
@Table(name = "business_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BusinessProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    // ========== Basic Information ==========

    @Column(name = "business_name", nullable = false)
    private String businessName;

    @Column(name = "business_description", columnDefinition = "TEXT")
    private String businessDescription;

    @Column(length = 500)
    private String tagline;

    @Column(name = "founding_year")
    private Integer foundingYear;

    // ========== Classification ==========

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "industry_id")
    private Industry industry;

    @Column(length = 255)
    private String niche;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "business_model", columnDefinition = "business_model")
    private BusinessModel businessModel;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "company_stage", columnDefinition = "company_stage")
    @Builder.Default
    private CompanyStage companyStage = CompanyStage.STARTUP;

    // ========== Location ==========

    @Column(name = "headquarters_country", length = 100)
    private String headquartersCountry;

    @Column(name = "headquarters_city", length = 255)
    private String headquartersCity;

    @Type(JsonType.class)
    @Column(name = "service_areas", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> serviceAreas = new ArrayList<>();

    @Column(name = "is_local_business")
    @Builder.Default
    private Boolean isLocalBusiness = false;

    // ========== Contact & Social ==========

    @Column(name = "website_url", columnDefinition = "TEXT")
    private String websiteUrl;

    @Column(length = 255)
    private String email;

    @Column(length = 50)
    private String phone;

    @Type(JsonType.class)
    @Column(name = "social_profiles", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, String> socialProfiles = new HashMap<>();

    // ========== Products & Services ==========

    @Type(JsonType.class)
    @Column(name = "products_services", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> productsServices = new ArrayList<>();

    // ========== Value Proposition ==========

    @Column(name = "value_proposition", columnDefinition = "TEXT")
    private String valueProposition;

    @Type(ListArrayType.class)
    @Column(name = "unique_selling_points", columnDefinition = "TEXT[]")
    @Builder.Default
    private List<String> uniqueSellingPoints = new ArrayList<>();

    @Type(ListArrayType.class)
    @Column(name = "key_differentiators", columnDefinition = "TEXT[]")
    @Builder.Default
    private List<String> keyDifferentiators = new ArrayList<>();

    // ========== Brand Voice ==========

    @Type(JsonType.class)
    @Column(name = "brand_voice", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> brandVoice = new HashMap<>();

    @Type(JsonType.class)
    @Column(name = "brand_colors", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, String> brandColors = new HashMap<>();

    // ========== Business Metrics ==========

    @Column(name = "annual_revenue_range", length = 100)
    private String annualRevenueRange;

    @Column(name = "employee_count_range", length = 100)
    private String employeeCountRange;

    @Column(name = "monthly_traffic_estimate")
    private Integer monthlyTrafficEstimate;

    @Column(name = "current_lead_volume")
    private Integer currentLeadVolume;

    @Column(name = "average_customer_value", precision = 12, scale = 2)
    private BigDecimal averageCustomerValue;

    // ========== Goals ==========

    @Type(JsonType.class)
    @Column(name = "marketing_goals", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> marketingGoals = new HashMap<>();

    @Column(name = "target_monthly_traffic")
    private Integer targetMonthlyTraffic;

    @Column(name = "target_monthly_leads")
    private Integer targetMonthlyLeads;

    @Column(name = "target_monthly_revenue", precision = 12, scale = 2)
    private BigDecimal targetMonthlyRevenue;

    // ========== AI Generated Fields ==========

    @Column(name = "ai_generated_at")
    private Instant aiGeneratedAt;

    @Column(name = "ai_confidence_score", precision = 3, scale = 2)
    private BigDecimal aiConfidenceScore;

    @Type(ListArrayType.class)
    @Column(name = "ai_warnings", columnDefinition = "TEXT[]")
    @Builder.Default
    private List<String> aiWarnings = new ArrayList<>();

    // ========== Source ==========

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "source_type", columnDefinition = "profile_source_type")
    @Builder.Default
    private ProfileSourceType sourceType = ProfileSourceType.MANUAL;

    @Column(name = "source_url", columnDefinition = "TEXT")
    private String sourceUrl;

    @Type(ListArrayType.class)
    @Column(name = "source_documents", columnDefinition = "TEXT[]")
    @Builder.Default
    private List<String> sourceDocuments = new ArrayList<>();

    // ========== Status ==========

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(columnDefinition = "profile_status")
    @Builder.Default
    private ProfileStatus status = ProfileStatus.DRAFT;

    @Column(name = "onboarding_completed")
    @Builder.Default
    private Boolean onboardingCompleted = false;

    @Column(name = "onboarding_step")
    @Builder.Default
    private Integer onboardingStep = 1;

    // ========== Relationships ==========

    @OneToMany(mappedBy = "businessProfile", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<TargetPersona> personas = new HashSet<>();

    @OneToMany(mappedBy = "businessProfile", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<CompetitorSnapshot> competitors = new HashSet<>();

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
     * Check if the profile was AI-generated.
     */
    public boolean isAiGenerated() {
        return aiGeneratedAt != null;
    }

    /**
     * Check if the profile is complete enough for activation.
     */
    public boolean isComplete() {
        return businessName != null && !businessName.isBlank()
            && (businessDescription != null && !businessDescription.isBlank())
            && industry != null;
    }

    /**
     * Activate the profile.
     */
    public void activate() {
        this.status = ProfileStatus.ACTIVE;
    }

    /**
     * Archive the profile.
     */
    public void archive() {
        this.status = ProfileStatus.ARCHIVED;
    }

    /**
     * Add a persona to this profile.
     */
    public void addPersona(TargetPersona persona) {
        personas.add(persona);
        persona.setBusinessProfile(this);
    }

    /**
     * Remove a persona from this profile.
     */
    public void removePersona(TargetPersona persona) {
        personas.remove(persona);
        persona.setBusinessProfile(null);
    }

    /**
     * Add a competitor to this profile.
     */
    public void addCompetitor(CompetitorSnapshot competitor) {
        competitors.add(competitor);
        competitor.setBusinessProfile(this);
    }

    /**
     * Get the organization ID.
     */
    public UUID getOrganizationId() {
        return organization != null ? organization.getId() : null;
    }

    /**
     * Get brand voice tone.
     */
    public String getBrandTone() {
        if (brandVoice == null) return null;
        Object tone = brandVoice.get("tone");
        return tone != null ? tone.toString() : null;
    }

    /**
     * Get brand voice personality.
     */
    public String getBrandPersonality() {
        if (brandVoice == null) return null;
        Object personality = brandVoice.get("personality");
        return personality != null ? personality.toString() : null;
    }
}
