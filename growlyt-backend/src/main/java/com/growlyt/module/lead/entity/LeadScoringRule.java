package com.growlyt.module.lead.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Lead scoring rule entity.
 */
@Entity
@Table(name = "lead_scoring_rules")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeadScoringRule {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id")
    private UUID organizationId;

    @Column(nullable = false)
    private String name;

    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ScoringCategory category;

    @Column(name = "rule_type", nullable = false)
    private String ruleType;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> conditions = new HashMap<>();

    @Column(name = "score_delta", nullable = false)
    private Integer scoreDelta;

    @Column(name = "max_occurrences")
    private Integer maxOccurrences;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "is_default")
    @Builder.Default
    private Boolean isDefault = false;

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
     * Common rule types.
     */
    public static final String TYPE_PAGE_VIEW = "PAGE_VIEW";
    public static final String TYPE_FORM_SUBMIT = "FORM_SUBMIT";
    public static final String TYPE_EMAIL_OPEN = "EMAIL_OPEN";
    public static final String TYPE_EMAIL_CLICK = "EMAIL_CLICK";
    public static final String TYPE_SESSION_PAGES = "SESSION_PAGES";
    public static final String TYPE_BLOG_VIEWS = "BLOG_VIEWS";
    public static final String TYPE_RETURN_VISIT = "RETURN_VISIT";
    public static final String TYPE_COMPANY_SIZE = "COMPANY_SIZE";
    public static final String TYPE_JOB_TITLE = "JOB_TITLE";
    public static final String TYPE_INDUSTRY = "INDUSTRY";
}
