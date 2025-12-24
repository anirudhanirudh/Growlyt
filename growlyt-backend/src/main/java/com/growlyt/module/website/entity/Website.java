package com.growlyt.module.website.entity;

import com.growlyt.module.onboarding.entity.BusinessProfile;
import com.growlyt.module.organization.entity.Organization;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.Type;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.*;

/**
 * Website entity representing a user's website (Company or Blog).
 */
@Entity
@Table(name = "websites")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Website {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_profile_id")
    private BusinessProfile businessProfile;

    // ========== Website Info ==========

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(columnDefinition = "website_type", nullable = false)
    private WebsiteType type;

    @Column(columnDefinition = "TEXT")
    private String description;

    // ========== Domain Configuration ==========

    @Column(unique = true)
    private String subdomain;

    @Column(name = "custom_domain")
    private String customDomain;

    // ========== Theme & Branding ==========

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "theme_id")
    private WebsiteTheme theme;

    @Type(JsonType.class)
    @Column(name = "theme_settings", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> themeSettings = new HashMap<>();

    @Type(JsonType.class)
    @Column(name = "brand_colors", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, String> brandColors = new HashMap<>();

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> typography = new HashMap<>();

    @Column(name = "custom_css", columnDefinition = "TEXT")
    private String customCss;

    // ========== SEO Settings ==========

    @Column(name = "site_title")
    private String siteTitle;

    @Column(name = "site_description", columnDefinition = "TEXT")
    private String siteDescription;

    @Column(name = "favicon_url", columnDefinition = "TEXT")
    private String faviconUrl;

    @Column(name = "og_image_url", columnDefinition = "TEXT")
    private String ogImageUrl;

    @Column(name = "robots_txt", columnDefinition = "TEXT")
    private String robotsTxt;

    @Column(name = "sitemap_url", columnDefinition = "TEXT")
    private String sitemapUrl;

    // ========== Analytics & Tracking ==========

    @Column(name = "google_analytics_id", length = 50)
    private String googleAnalyticsId;

    @Column(name = "google_tag_manager_id", length = 50)
    private String googleTagManagerId;

    @Column(name = "facebook_pixel_id", length = 50)
    private String facebookPixelId;

    @Column(name = "custom_head_scripts", columnDefinition = "TEXT")
    private String customHeadScripts;

    @Column(name = "custom_body_scripts", columnDefinition = "TEXT")
    private String customBodyScripts;

    // ========== Generation ==========

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "generation_status", columnDefinition = "generation_status")
    @Builder.Default
    private GenerationStatus generationStatus = GenerationStatus.PENDING;

    @Column(name = "generation_task_id")
    private String generationTaskId;

    @Column(name = "generation_progress")
    @Builder.Default
    private Integer generationProgress = 0;

    @Column(name = "generation_current_step")
    private String generationCurrentStep;

    @Column(name = "generated_at")
    private Instant generatedAt;

    // ========== Status ==========

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(columnDefinition = "website_status")
    @Builder.Default
    private WebsiteStatus status = WebsiteStatus.DRAFT;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(name = "last_published_at")
    private Instant lastPublishedAt;

    @Column(name = "published_version")
    @Builder.Default
    private Integer publishedVersion = 0;

    // ========== URLs ==========

    @Column(name = "preview_url", columnDefinition = "TEXT")
    private String previewUrl;

    @Column(name = "live_url", columnDefinition = "TEXT")
    private String liveUrl;

    // ========== Relationships ==========

    @OneToMany(mappedBy = "website", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC")
    @Builder.Default
    private List<WebsitePage> pages = new ArrayList<>();

    @OneToMany(mappedBy = "website", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<DomainConfig> domains = new ArrayList<>();

    @OneToMany(mappedBy = "website", cascade = CascadeType.ALL)
    @OrderBy("createdAt DESC")
    @Builder.Default
    private List<PublishHistory> publishHistory = new ArrayList<>();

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
     * Check if the website is published.
     */
    public boolean isPublished() {
        return status == WebsiteStatus.PUBLISHED;
    }

    /**
     * Check if the website is being generated.
     */
    public boolean isGenerating() {
        return status == WebsiteStatus.GENERATING ||
               generationStatus == GenerationStatus.IN_PROGRESS ||
               generationStatus == GenerationStatus.QUEUED;
    }

    /**
     * Check if the website has been generated.
     */
    public boolean isGenerated() {
        return generatedAt != null && generationStatus == GenerationStatus.COMPLETED;
    }

    /**
     * Get the public URL for this website.
     */
    public String getPublicUrl() {
        if (customDomain != null && !customDomain.isBlank()) {
            return "https://" + customDomain;
        }
        if (subdomain != null && !subdomain.isBlank()) {
            return "https://" + subdomain + ".growlyt.site";
        }
        return null;
    }

    /**
     * Get page count.
     */
    public int getPageCount() {
        return pages != null ? pages.size() : 0;
    }

    /**
     * Add a page to this website.
     */
    public void addPage(WebsitePage page) {
        pages.add(page);
        page.setWebsite(this);
    }

    /**
     * Remove a page from this website.
     */
    public void removePage(WebsitePage page) {
        pages.remove(page);
        page.setWebsite(null);
    }

    /**
     * Add a domain configuration.
     */
    public void addDomain(DomainConfig domain) {
        domains.add(domain);
        domain.setWebsite(this);
    }

    /**
     * Get the primary domain configuration.
     */
    public Optional<DomainConfig> getPrimaryDomain() {
        return domains.stream()
                .filter(DomainConfig::getIsPrimary)
                .findFirst();
    }

    /**
     * Check if the website is a Company type.
     */
    public boolean isCompanyType() {
        return type == WebsiteType.COMPANY;
    }

    /**
     * Check if the website is a Blog type.
     */
    public boolean isBlogType() {
        return type == WebsiteType.BLOG;
    }

    /**
     * Publish the website.
     */
    public void publish() {
        this.status = WebsiteStatus.PUBLISHED;
        this.publishedAt = this.publishedAt == null ? Instant.now() : this.publishedAt;
        this.lastPublishedAt = Instant.now();
        this.publishedVersion++;
    }

    /**
     * Unpublish the website.
     */
    public void unpublish() {
        this.status = WebsiteStatus.PAUSED;
    }

    /**
     * Archive the website.
     */
    public void archive() {
        this.status = WebsiteStatus.ARCHIVED;
    }

    /**
     * Start generation process.
     */
    public void startGeneration(String taskId) {
        this.status = WebsiteStatus.GENERATING;
        this.generationStatus = GenerationStatus.QUEUED;
        this.generationTaskId = taskId;
        this.generationProgress = 0;
    }

    /**
     * Complete generation process.
     */
    public void completeGeneration() {
        this.status = WebsiteStatus.DRAFT;
        this.generationStatus = GenerationStatus.COMPLETED;
        this.generatedAt = Instant.now();
        this.generationProgress = 100;
    }

    /**
     * Fail generation process.
     */
    public void failGeneration() {
        this.status = WebsiteStatus.DRAFT;
        this.generationStatus = GenerationStatus.FAILED;
    }
}
