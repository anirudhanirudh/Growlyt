package com.growlyt.module.differentiation.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Industry vertical entity for vertical domination strategy.
 */
@Entity
@Table(name = "industry_verticals")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IndustryVertical {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(unique = true, nullable = false, length = 50)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 100)
    private String icon;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "default_tone", length = 50)
    @Builder.Default
    private String defaultTone = "professional";

    @Column(name = "default_content_length")
    @Builder.Default
    private Integer defaultContentLength = 1500;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "compliance_requirements", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> complianceRequirements = List.of();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "seed_keywords", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> seedKeywords = List.of();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "seed_competitors", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> seedCompetitors = List.of();

    @Column(name = "organization_count")
    @Builder.Default
    private Integer organizationCount = 0;

    @Column(name = "template_count")
    @Builder.Default
    private Integer templateCount = 0;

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
}
