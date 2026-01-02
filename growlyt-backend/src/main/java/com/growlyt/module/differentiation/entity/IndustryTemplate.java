package com.growlyt.module.differentiation.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Industry-specific content templates.
 */
@Entity
@Table(name = "industry_templates")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IndustryTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "industry_id", nullable = false)
    private IndustryVertical industry;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "template_type", nullable = false, length = 50)
    private String templateType;

    @Column(name = "title_template", length = 500)
    private String titleTemplate;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "outline_template", columnDefinition = "jsonb", nullable = false)
    private Map<String, Object> outlineTemplate;

    @Column(name = "content_template", columnDefinition = "TEXT")
    private String contentTemplate;

    @Column(name = "meta_title_template", length = 200)
    private String metaTitleTemplate;

    @Column(name = "meta_description_template", length = 500)
    private String metaDescriptionTemplate;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> variables = List.of();

    @Column(name = "target_keyword_pattern")
    private String targetKeywordPattern;

    @Column(name = "suggested_word_count")
    private Integer suggestedWordCount;

    @Column(name = "suggested_headings")
    private Integer suggestedHeadings;

    @Column(name = "usage_count")
    @Builder.Default
    private Integer usageCount = 0;

    @Column(name = "avg_seo_score", precision = 5, scale = 2)
    private BigDecimal avgSeoScore;

    @Column(name = "avg_traffic_generated")
    private Integer avgTrafficGenerated;

    @Column(name = "is_featured")
    @Builder.Default
    private Boolean isFeatured = false;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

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

    public void incrementUsageCount() {
        this.usageCount++;
    }
}
