package com.growlyt.module.website.entity;

import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.Type;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.*;

/**
 * Website page entity representing individual pages within a website.
 */
@Entity
@Table(name = "website_pages", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"website_id", "slug"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WebsitePage {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "website_id", nullable = false)
    private Website website;

    // ========== Page Info ==========

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String slug;

    @Column(name = "page_type", nullable = false, length = 100)
    private String pageType;

    @Column(columnDefinition = "TEXT")
    private String description;

    // ========== Content ==========

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> content = new HashMap<>();

    @Column(name = "html_content", columnDefinition = "TEXT")
    private String htmlContent;

    // ========== SEO ==========

    @Column(name = "meta_title")
    private String metaTitle;

    @Column(name = "meta_description", columnDefinition = "TEXT")
    private String metaDescription;

    @Column(name = "og_title")
    private String ogTitle;

    @Column(name = "og_description", columnDefinition = "TEXT")
    private String ogDescription;

    @Column(name = "og_image_url", columnDefinition = "TEXT")
    private String ogImageUrl;

    @Column(name = "canonical_url", columnDefinition = "TEXT")
    private String canonicalUrl;

    @Column(name = "no_index")
    @Builder.Default
    private Boolean noIndex = false;

    // ========== Template ==========

    @Column(name = "template_id", length = 100)
    private String templateId;

    @Type(JsonType.class)
    @Column(name = "template_settings", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> templateSettings = new HashMap<>();

    // ========== Hierarchy ==========

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private WebsitePage parent;

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL)
    @OrderBy("sortOrder ASC")
    @Builder.Default
    private List<WebsitePage> children = new ArrayList<>();

    @Column(name = "sort_order")
    @Builder.Default
    private Integer sortOrder = 0;

    @Column(name = "is_in_navigation")
    @Builder.Default
    private Boolean isInNavigation = true;

    @Column(name = "navigation_label")
    private String navigationLabel;

    // ========== Status ==========

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(columnDefinition = "page_status")
    @Builder.Default
    private PageStatus status = PageStatus.DRAFT;

    @Column(name = "published_at")
    private Instant publishedAt;

    // ========== Version Control ==========

    @Column
    @Builder.Default
    private Integer version = 1;

    @Column(name = "published_version")
    private Integer publishedVersion;

    @Column(name = "has_unpublished_changes")
    @Builder.Default
    private Boolean hasUnpublishedChanges = false;

    // ========== Relationships ==========

    @OneToMany(mappedBy = "page", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC")
    @Builder.Default
    private List<PageSection> sections = new ArrayList<>();

    @OneToMany(mappedBy = "page", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("version DESC")
    @Builder.Default
    private List<PageVersion> versions = new ArrayList<>();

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
     * Get the website ID.
     */
    public UUID getWebsiteId() {
        return website != null ? website.getId() : null;
    }

    /**
     * Check if the page is published.
     */
    public boolean isPublished() {
        return status == PageStatus.PUBLISHED;
    }

    /**
     * Check if the page has a parent.
     */
    public boolean hasParent() {
        return parent != null;
    }

    /**
     * Check if the page has children.
     */
    public boolean hasChildren() {
        return children != null && !children.isEmpty();
    }

    /**
     * Get the navigation label or default to title.
     */
    public String getNavigationDisplayLabel() {
        return navigationLabel != null && !navigationLabel.isBlank() ? navigationLabel : title;
    }

    /**
     * Get the full URL path for this page.
     */
    public String getFullPath() {
        if (parent == null) {
            return slug;
        }
        return parent.getFullPath() + "/" + slug;
    }

    /**
     * Get section count.
     */
    public int getSectionCount() {
        return sections != null ? sections.size() : 0;
    }

    /**
     * Add a section to this page.
     */
    public void addSection(PageSection section) {
        sections.add(section);
        section.setPage(this);
    }

    /**
     * Remove a section from this page.
     */
    public void removeSection(PageSection section) {
        sections.remove(section);
        section.setPage(null);
    }

    /**
     * Get sections as a list from content JSON (for pages using embedded sections).
     */
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> getContentSections() {
        if (content == null) return new ArrayList<>();
        Object sectionsObj = content.get("sections");
        if (sectionsObj instanceof List) {
            return (List<Map<String, Object>>) sectionsObj;
        }
        return new ArrayList<>();
    }

    /**
     * Publish the page.
     */
    public void publish() {
        this.status = PageStatus.PUBLISHED;
        this.publishedAt = Instant.now();
        this.publishedVersion = this.version;
        this.hasUnpublishedChanges = false;
    }

    /**
     * Unpublish the page (set to draft).
     */
    public void unpublish() {
        this.status = PageStatus.DRAFT;
    }

    /**
     * Archive the page.
     */
    public void archive() {
        this.status = PageStatus.ARCHIVED;
    }

    /**
     * Mark as having unpublished changes.
     */
    public void markAsChanged() {
        this.hasUnpublishedChanges = true;
    }

    /**
     * Check if this is a home page.
     */
    public boolean isHomePage() {
        return "HOME".equals(pageType) || "/".equals(slug) || "".equals(slug);
    }

    /**
     * Check if this is a blog-related page.
     */
    public boolean isBlogPage() {
        return pageType != null && (
            pageType.equals("BLOG_LIST") ||
            pageType.equals("BLOG_POST") ||
            pageType.equals("BLOG_CATEGORY") ||
            pageType.equals("BLOG_AUTHOR")
        );
    }
}
