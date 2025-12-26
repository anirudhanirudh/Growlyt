package com.growlyt.module.seo.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

/**
 * Reference table for SEO issue types.
 */
@Entity
@Table(name = "seo_issue_types")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeoIssueType {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "issue_code", unique = true, nullable = false, length = 100)
    private String issueCode;

    @Column(nullable = false, length = 50)
    private String category;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "default_severity", nullable = false, columnDefinition = "seo_issue_severity")
    private SeoIssueSeverity defaultSeverity;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String recommendation;

    @Column(name = "auto_fixable")
    @Builder.Default
    private Boolean autoFixable = false;

    @Column(name = "fix_effort", length = 50)
    private String fixEffort;

    @Column(name = "fix_impact", length = 50)
    private String fixImpact;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;
}
