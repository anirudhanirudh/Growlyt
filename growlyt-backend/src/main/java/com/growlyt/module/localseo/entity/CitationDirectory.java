package com.growlyt.module.localseo.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Citation directory reference entity (Yelp, YP, BBB, etc.).
 */
@Entity
@Table(name = "citation_directories")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CitationDirectory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "domain", nullable = false, unique = true)
    private String domain;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "category")
    private String category; // general, industry_specific, local

    @Column(name = "industry")
    private String industry;

    @Column(name = "country")
    private String country;

    @Column(name = "domain_authority")
    private Integer domainAuthority;

    @Column(name = "is_free")
    @Builder.Default
    private Boolean isFree = true;

    @Column(name = "submission_url")
    private String submissionUrl;

    @Column(name = "submission_type")
    private String submissionType; // manual, api, automated

    @Column(name = "avg_indexing_days")
    private Integer avgIndexingDays;

    @Column(name = "requires_verification")
    @Builder.Default
    private Boolean requiresVerification = false;

    @Column(name = "supports_images")
    @Builder.Default
    private Boolean supportsImages = false;

    @Column(name = "supports_hours")
    @Builder.Default
    private Boolean supportsHours = false;

    @Column(name = "supports_description")
    @Builder.Default
    private Boolean supportsDescription = true;

    @Column(name = "logo_url")
    private String logoUrl;

    @Column(name = "priority")
    @Builder.Default
    private Integer priority = 50;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = new HashMap<>();

    @Column(name = "created_at")
    @Builder.Default
    private Instant createdAt = Instant.now();
}
