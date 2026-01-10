package com.growlyt.module.content.entity;

import com.growlyt.module.user.entity.User;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.website.entity.MediaAsset;
import com.growlyt.module.website.entity.Website;
import com.growlyt.module.website.entity.WebsitePage;
import io.hypersistence.utils.hibernate.type.array.ListArrayType;
import io.hypersistence.utils.hibernate.type.array.UUIDArrayType;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Article entity for content management.
 */
@Entity
@Table(name = "articles")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Article {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "website_id")
    private Website website;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "page_id")
    private WebsitePage page;

    @Column(nullable = false, length = 500)
    private String title;

    @Column(nullable = false, length = 500)
    private String slug;

    @Column(columnDefinition = "TEXT")
    private String excerpt;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Type(JsonType.class)
    @Column(name = "content_json", columnDefinition = "jsonb")
    private Map<String, Object> contentJson;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "content_type", nullable = false, columnDefinition = "content_type")
    private ContentType contentType;

    @Column(name = "word_count")
    @Builder.Default
    private Integer wordCount = 0;

    @Column(name = "reading_time_minutes")
    @Builder.Default
    private Integer readingTimeMinutes = 0;

    // SEO Fields
    @Column(name = "meta_title")
    private String metaTitle;

    @Column(name = "meta_description", columnDefinition = "TEXT")
    private String metaDescription;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_keyword_id")
    private Keyword targetKeyword;

    @Type(UUIDArrayType.class)
    @Column(name = "secondary_keywords", columnDefinition = "uuid[]")
    @Builder.Default
    private UUID[] secondaryKeywords = new UUID[0];

    @Column(name = "focus_keyphrase")
    private String focusKeyphrase;

    // Media
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "featured_image_id")
    private MediaAsset featuredImage;

    @Column(name = "featured_image_alt", columnDefinition = "TEXT")
    private String featuredImageAlt;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> images = new ArrayList<>();

    // Author
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id")
    private User author;

    @Column(name = "author_name")
    private String authorName;

    @Column(name = "author_bio", columnDefinition = "TEXT")
    private String authorBio;

    // Organization/Categorization
    @Column
    private String category;

    @Type(ListArrayType.class)
    @Column(columnDefinition = "text[]")
    @Builder.Default
    private List<String> tags = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cluster_id")
    private KeywordCluster cluster;

    // AI Generation
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "brief_id")
    private ContentBrief brief;

    @Column(name = "ai_generated")
    @Builder.Default
    private Boolean aiGenerated = false;

    @Column(name = "ai_model")
    private String aiModel;

    @Column(name = "generation_prompt_hash")
    private String generationPromptHash;

    // SEO Scores
    @Column(name = "seo_score")
    private Integer seoScore;

    @Column(name = "readability_score")
    private Integer readabilityScore;

    @Column(name = "content_score")
    private Integer contentScore;

    @Type(JsonType.class)
    @Column(name = "seo_analysis", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> seoAnalysis = new HashMap<>();

    // AI-Generated Sections with Image Prompts
    @Type(JsonType.class)
    @Column(name = "sections", columnDefinition = "jsonb")
    @Builder.Default
    private List<ArticleSection> sections = new ArrayList<>();

    @Type(JsonType.class)
    @Column(name = "image_prompts", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, String> imagePrompts = new HashMap<>();

    // Publishing
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(columnDefinition = "content_status")
    @Builder.Default
    private ContentStatus status = ContentStatus.DRAFT;

    @Column(name = "scheduled_at")
    private Instant scheduledAt;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(name = "last_modified_at")
    private Instant lastModifiedAt;

    // Version Control
    @Column
    @Builder.Default
    private Integer version = 1;

    @Column(name = "published_version")
    private Integer publishedVersion;

    // Performance
    @Column(name = "total_views")
    @Builder.Default
    private Integer totalViews = 0;

    @Column(name = "unique_views")
    @Builder.Default
    private Integer uniqueViews = 0;

    @Column(name = "avg_time_on_page")
    private Integer avgTimeOnPage;

    @Column(name = "bounce_rate", precision = 5, scale = 2)
    private BigDecimal bounceRate;

    @OneToMany(mappedBy = "article", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ArticleVersion> versions = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    // Business methods

    public void publish() {
        this.status = ContentStatus.PUBLISHED;
        this.publishedAt = Instant.now();
        this.publishedVersion = this.version;
        this.lastModifiedAt = Instant.now();
    }

    public void unpublish() {
        this.status = ContentStatus.ARCHIVED;
        this.lastModifiedAt = Instant.now();
    }

    public void schedule(Instant scheduledAt) {
        this.status = ContentStatus.SCHEDULED;
        this.scheduledAt = scheduledAt;
        this.lastModifiedAt = Instant.now();
    }

    public void saveDraft() {
        this.status = ContentStatus.DRAFT;
        this.version++;
        this.lastModifiedAt = Instant.now();
    }

    public void submitForReview() {
        this.status = ContentStatus.REVIEW;
        this.lastModifiedAt = Instant.now();
    }

    public void calculateWordCount() {
        if (content != null) {
            this.wordCount = content.split("\\s+").length;
            this.readingTimeMinutes = Math.max(1, wordCount / 200);
        }
    }

    public boolean hasUnpublishedChanges() {
        return publishedVersion != null && version > publishedVersion;
    }

    public String getUrl() {
        if (website != null && website.getCustomDomain() != null) {
            return "https://" + website.getCustomDomain() + "/blog/" + slug;
        }
        if (website != null && website.getSubdomain() != null) {
            return "https://" + website.getSubdomain() + ".growlyt.site/blog/" + slug;
        }
        return "/blog/" + slug;
    }

    /**
     * Represents a section of an AI-generated article with heading, content, and image prompt.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ArticleSection {
        /**
         * Unique identifier for the section.
         */
        private String id;

        /**
         * Heading level: H2 or H3.
         */
        private String headingLevel;

        /**
         * Section heading text.
         */
        private String heading;

        /**
         * Section content in HTML format.
         */
        private String content;

        /**
         * DALL-E image prompt for this section.
         */
        private String imagePrompt;

        /**
         * URL of generated image (if generated).
         */
        private String imageUrl;

        /**
         * ID of generated MediaAsset (if generated).
         */
        private String imageId;

        /**
         * Word count of this section.
         */
        private Integer wordCount;

        /**
         * Display order of this section.
         */
        private Integer order;
    }
}
