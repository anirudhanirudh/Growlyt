package com.growlyt.module.seo.entity;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.website.entity.Website;
import com.growlyt.module.website.entity.WebsitePage;
import io.hypersistence.utils.hibernate.type.array.ListArrayType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Page index status tracking entity.
 */
@Entity
@Table(name = "index_status", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"website_id", "url"})
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IndexStatus {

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
    @JoinColumn(name = "page_id")
    private WebsitePage page;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String url;

    @Column(name = "is_indexed")
    private Boolean isIndexed;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "index_state", columnDefinition = "index_state")
    @Builder.Default
    private IndexState indexState = IndexState.PENDING;

    @Column(name = "coverage_state", length = 100)
    private String coverageState;

    @Column(name = "last_crawl_time")
    private Instant lastCrawlTime;

    @Column(name = "crawl_allowed")
    private Boolean crawlAllowed;

    @Column(name = "indexing_allowed")
    private Boolean indexingAllowed;

    @Column(name = "robots_txt_state", length = 100)
    private String robotsTxtState;

    @Column(name = "canonical_url", columnDefinition = "TEXT")
    private String canonicalUrl;

    @Type(ListArrayType.class)
    @Column(name = "indexing_issues", columnDefinition = "text[]")
    @Builder.Default
    private List<String> indexingIssues = new ArrayList<>();

    @Column(name = "last_indexing_request_at")
    private Instant lastIndexingRequestAt;

    @Column(name = "indexing_request_status", length = 50)
    private String indexingRequestStatus;

    @Column(name = "checked_at")
    @Builder.Default
    private Instant checkedAt = Instant.now();

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    // Business methods

    public void updateIndexState(boolean indexed) {
        this.isIndexed = indexed;
        this.indexState = indexed ? IndexState.INDEXED : IndexState.NOT_INDEXED;
        this.checkedAt = Instant.now();
    }

    public void requestIndexing() {
        this.lastIndexingRequestAt = Instant.now();
        this.indexingRequestStatus = "REQUESTED";
    }

    public void addIndexingIssue(String issue) {
        if (this.indexingIssues == null) {
            this.indexingIssues = new ArrayList<>();
        }
        if (!this.indexingIssues.contains(issue)) {
            this.indexingIssues.add(issue);
        }
    }
}
