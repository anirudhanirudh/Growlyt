package com.growlyt.module.localseo.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * NAP consistency audit result entity.
 */
@Entity
@Table(name = "nap_audit_results")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NapAuditResult {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "gbp_profile_id")
    private UUID gbpProfileId;

    @Column(name = "audit_date")
    @Builder.Default
    private Instant auditDate = Instant.now();

    @Column(name = "overall_score", nullable = false)
    private Integer overallScore;

    @Column(name = "total_citations_checked")
    @Builder.Default
    private Integer totalCitationsChecked = 0;

    @Column(name = "consistent_citations")
    @Builder.Default
    private Integer consistentCitations = 0;

    @Column(name = "inconsistent_citations")
    @Builder.Default
    private Integer inconsistentCitations = 0;

    @Column(name = "missing_citations")
    @Builder.Default
    private Integer missingCitations = 0;

    @Column(name = "canonical_name")
    private String canonicalName;

    @Column(name = "canonical_address", columnDefinition = "TEXT")
    private String canonicalAddress;

    @Column(name = "canonical_phone")
    private String canonicalPhone;

    @Column(name = "canonical_website")
    private String canonicalWebsite;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "issues", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> issues = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "recommendations", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> recommendations = new ArrayList<>();

    @Column(name = "previous_score")
    private Integer previousScore;

    @Column(name = "score_change")
    private Integer scoreChange;

    @Column(name = "created_at")
    @Builder.Default
    private Instant createdAt = Instant.now();
}
