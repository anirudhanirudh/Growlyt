package com.growlyt.module.content.entity;

import com.growlyt.module.organization.entity.Organization;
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

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Content brief for planning and guiding content creation.
 */
@Entity
@Table(name = "content_briefs")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContentBrief {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    // Direct organization ID for queries without join
    @Column(name = "organization_id", insertable = false, updatable = false)
    private UUID organizationId;

    // External site reference for external site content briefs
    @Column(name = "external_site_id")
    private UUID externalSiteId;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, length = 500)
    private String title;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_keyword_id")
    private Keyword targetKeyword;

    @Type(UUIDArrayType.class)
    @Column(name = "secondary_keywords", columnDefinition = "uuid[]")
    @Builder.Default
    private UUID[] secondaryKeywords = new UUID[0];

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "content_type", nullable = false, columnDefinition = "content_type")
    private ContentType contentType;

    @Column(name = "target_word_count")
    @Builder.Default
    private Integer targetWordCount = 1500;

    @Column(name = "target_audience")
    private String targetAudience;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private BriefOutline outline = new BriefOutline();

    @Type(ListArrayType.class)
    @Column(name = "key_points", columnDefinition = "text[]")
    @Builder.Default
    private List<String> keyPoints = new ArrayList<>();

    @Type(ListArrayType.class)
    @Column(name = "questions_to_answer", columnDefinition = "text[]")
    @Builder.Default
    private List<String> questionsToAnswer = new ArrayList<>();

    @Type(ListArrayType.class)
    @Column(name = "title_suggestions", columnDefinition = "text[]")
    @Builder.Default
    private List<String> titleSuggestions = new ArrayList<>();

    @Column(name = "meta_description_suggestion", columnDefinition = "TEXT")
    private String metaDescriptionSuggestion;

    @Type(JsonType.class)
    @Column(name = "internal_links_suggested", columnDefinition = "jsonb")
    @Builder.Default
    private List<InternalLinkSuggestion> internalLinksSuggested = new ArrayList<>();

    @Type(JsonType.class)
    @Column(name = "external_sources", columnDefinition = "jsonb")
    @Builder.Default
    private List<ExternalSource> externalSources = new ArrayList<>();

    @Type(JsonType.class)
    @Column(name = "competitor_content", columnDefinition = "jsonb")
    @Builder.Default
    private List<CompetitorContent> competitorContent = new ArrayList<>();

    @Type(ListArrayType.class)
    @Column(name = "content_gaps", columnDefinition = "text[]")
    @Builder.Default
    private List<String> contentGaps = new ArrayList<>();

    @Type(JsonType.class)
    @Column(name = "ai_recommendations", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> aiRecommendations = new HashMap<>();

    @Column
    @Builder.Default
    private String status = "DRAFT";

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    // Nested classes for structured data

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BriefOutline {
        @Builder.Default
        private List<OutlineSection> sections = new ArrayList<>();
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class OutlineSection {
        private String heading;
        private String type;
        @Builder.Default
        private List<String> points = new ArrayList<>();
        private Integer targetWords;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InternalLinkSuggestion {
        private String text;
        private String targetUrl;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExternalSource {
        private String title;
        private String url;
        private String authority;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CompetitorContent {
        private String url;
        private String title;
        private Integer wordCount;
        private List<String> strengths;
        private List<String> gaps;
    }

    // Business methods

    public void approve() {
        this.status = "APPROVED";
    }

    public void markInProgress() {
        this.status = "IN_PROGRESS";
    }

    public void markCompleted() {
        this.status = "COMPLETED";
    }
}
