package com.growlyt.module.external.entity;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

/**
 * Entity representing an SEO issue detected on an external website page.
 * Issues are categorized by type, severity, and status.
 */
@Entity
@Table(name = "external_seo_issues")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExternalSeoIssue {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "external_site_id", nullable = false)
    private ExternalSite externalSite;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "audit_id")
    private ExternalSeoAudit audit;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "page_id")
    private ExternalPage page;

    // ========== Issue Details ==========

    @Column(name = "issue_type", nullable = false, length = 100)
    private String issueType;

    @Column(nullable = false, length = 100)
    private String category; // Technical, Content, Performance, Mobile, Security, Accessibility

    @Column(nullable = false, length = 20)
    private String severity; // CRITICAL, HIGH, MEDIUM, LOW

    @Column(nullable = false, length = 500)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    // ========== Affected Resource ==========

    @Column(name = "affected_url", columnDefinition = "TEXT")
    private String affectedUrl;

    @Column(name = "affected_element", columnDefinition = "TEXT")
    private String affectedElement;

    // ========== Recommendation ==========

    @Column(columnDefinition = "TEXT")
    private String recommendation;

    @Column(name = "fix_effort", length = 50)
    private String fixEffort; // LOW, MEDIUM, HIGH

    @Column(name = "fix_impact", length = 50)
    private String fixImpact; // LOW, MEDIUM, HIGH

    // ========== Status ==========

    @Column(length = 20)
    @Builder.Default
    private String status = "OPEN"; // OPEN, ACKNOWLEDGED, IN_PROGRESS, FIXED, WONT_FIX

    @Column(name = "acknowledged_at")
    private Instant acknowledgedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "acknowledged_by")
    private User acknowledgedBy;

    @Column(columnDefinition = "TEXT")
    private String notes;

    // ========== Tracking ==========

    @Column(name = "first_detected_at", updatable = false)
    @Builder.Default
    private Instant firstDetectedAt = Instant.now();

    @Column(name = "last_detected_at")
    @Builder.Default
    private Instant lastDetectedAt = Instant.now();

    @Column
    @Builder.Default
    private Integer occurrences = 1;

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
     * Get the organization ID.
     */
    public UUID getOrganizationId() {
        return organization != null ? organization.getId() : null;
    }

    /**
     * Get the external site ID.
     */
    public UUID getExternalSiteId() {
        return externalSite != null ? externalSite.getId() : null;
    }

    /**
     * Get the page ID.
     */
    public UUID getPageId() {
        return page != null ? page.getId() : null;
    }

    /**
     * Check if issue is open.
     */
    public boolean isOpen() {
        return "OPEN".equals(status);
    }

    /**
     * Check if issue is critical.
     */
    public boolean isCritical() {
        return "CRITICAL".equals(severity);
    }

    /**
     * Check if issue is high severity.
     */
    public boolean isHighSeverity() {
        return "CRITICAL".equals(severity) || "HIGH".equals(severity);
    }

    /**
     * Acknowledge the issue.
     */
    public void acknowledge(User user) {
        this.status = "ACKNOWLEDGED";
        this.acknowledgedAt = Instant.now();
        this.acknowledgedBy = user;
    }

    /**
     * Mark as in progress.
     */
    public void markInProgress() {
        this.status = "IN_PROGRESS";
    }

    /**
     * Mark as fixed.
     */
    public void markFixed() {
        this.status = "FIXED";
    }

    /**
     * Mark as won't fix.
     */
    public void markWontFix(String reason) {
        this.status = "WONT_FIX";
        this.notes = reason;
    }

    /**
     * Reopen the issue.
     */
    public void reopen() {
        this.status = "OPEN";
    }

    /**
     * Record another occurrence.
     */
    public void recordOccurrence() {
        this.lastDetectedAt = Instant.now();
        this.occurrences = (this.occurrences != null ? this.occurrences : 0) + 1;
    }

    /**
     * Get priority score (lower = higher priority).
     * Combines severity and fix impact.
     */
    public int getPriorityScore() {
        int severityScore = switch (severity != null ? severity : "LOW") {
            case "CRITICAL" -> 1;
            case "HIGH" -> 2;
            case "MEDIUM" -> 3;
            case "LOW" -> 4;
            default -> 5;
        };

        int impactScore = switch (fixImpact != null ? fixImpact : "LOW") {
            case "HIGH" -> 1;
            case "MEDIUM" -> 2;
            case "LOW" -> 3;
            default -> 4;
        };

        return severityScore * 10 + impactScore;
    }
}
