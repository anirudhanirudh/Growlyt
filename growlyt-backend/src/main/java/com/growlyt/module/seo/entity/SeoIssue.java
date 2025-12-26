package com.growlyt.module.seo.entity;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.user.entity.User;
import com.growlyt.module.website.entity.Website;
import com.growlyt.module.website.entity.WebsitePage;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

/**
 * SEO issue entity for issue tracking and management.
 */
@Entity
@Table(name = "seo_issues")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeoIssue {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "website_id", nullable = false)
    private Website website;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "audit_id")
    private SeoAudit audit;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "page_id")
    private WebsitePage page;

    // Issue Details
    @Column(name = "issue_type", nullable = false, length = 100)
    private String issueType;

    @Column(nullable = false, length = 100)
    private String category;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(nullable = false, columnDefinition = "seo_issue_severity")
    private SeoIssueSeverity severity;

    @Column(nullable = false, length = 500)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    // Affected Resource
    @Column(name = "affected_url", columnDefinition = "TEXT")
    private String affectedUrl;

    @Column(name = "affected_element", columnDefinition = "TEXT")
    private String affectedElement;

    // Fix Information
    @Column(columnDefinition = "TEXT")
    private String recommendation;

    @Column(name = "auto_fixable")
    @Builder.Default
    private Boolean autoFixable = false;

    @Column(name = "fix_effort", length = 50)
    private String fixEffort;

    @Column(name = "fix_impact", length = 50)
    private String fixImpact;

    // Status
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(columnDefinition = "seo_issue_status")
    @Builder.Default
    private SeoIssueStatus status = SeoIssueStatus.OPEN;

    @Column(name = "fixed_at")
    private Instant fixedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fixed_by")
    private User fixedBy;

    @Column(name = "fix_notes", columnDefinition = "TEXT")
    private String fixNotes;

    // Tracking
    @Column(name = "first_detected_at")
    @Builder.Default
    private Instant firstDetectedAt = Instant.now();

    @Column(name = "last_detected_at")
    @Builder.Default
    private Instant lastDetectedAt = Instant.now();

    @Column
    @Builder.Default
    private Integer occurrences = 1;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    // Business methods

    public void markFixed(User user, String notes) {
        this.status = SeoIssueStatus.FIXED;
        this.fixedAt = Instant.now();
        this.fixedBy = user;
        this.fixNotes = notes;
    }

    public void markIgnored(String notes) {
        this.status = SeoIssueStatus.IGNORED;
        this.fixNotes = notes;
    }

    public void incrementOccurrence() {
        this.occurrences++;
        this.lastDetectedAt = Instant.now();
    }

    public void reopen() {
        this.status = SeoIssueStatus.OPEN;
        this.fixedAt = null;
        this.fixedBy = null;
        this.fixNotes = null;
    }
}
