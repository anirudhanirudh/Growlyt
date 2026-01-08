package com.growlyt.module.external.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

/**
 * Entity for tracking Google index status for external site pages (BE-349).
 */
@Entity
@Table(name = "external_index_status",
        uniqueConstraints = @UniqueConstraint(columnNames = {"external_site_id", "page_url"}))
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExternalIndexStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "external_site_id", nullable = false)
    private UUID externalSiteId;

    @Column(name = "page_url", nullable = false, length = 2000)
    private String pageUrl;

    // Index status from GSC
    @Column(name = "coverage_state", length = 100)
    private String coverageState; // "Submitted and indexed", "Crawled - currently not indexed", etc.

    @Column(name = "indexing_state", length = 100)
    private String indexingState; // "INDEXING_ALLOWED", "BLOCKED_BY_ROBOTS_TXT", etc.

    @Column(name = "page_fetch_state", length = 100)
    private String pageFetchState;

    @Column(name = "robots_txt_state", length = 100)
    private String robotsTxtState;

    // Last check
    @Column(name = "last_checked_at")
    private Instant lastCheckedAt;

    @Column(name = "last_crawled_at")
    private Instant lastCrawledAt;

    // Request indexing
    @Column(name = "indexing_requested_at")
    private Instant indexingRequestedAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    // Business methods
    public boolean isIndexed() {
        return coverageState != null && coverageState.contains("indexed");
    }

    public boolean isBlocked() {
        return indexingState != null && indexingState.contains("BLOCKED");
    }

    public void markChecked() {
        this.lastCheckedAt = Instant.now();
    }

    public void requestIndexing() {
        this.indexingRequestedAt = Instant.now();
    }
}
