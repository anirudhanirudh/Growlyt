package com.growlyt.module.distribution.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Available syndication destinations (Medium, LinkedIn Articles, etc.).
 */
@Entity
@Table(name = "syndication_channels")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SyndicationChannel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "channel_type", nullable = false, length = 30)
    private String channelType; // medium, linkedin_articles, industry_pub, podcast, haro

    @Column(name = "domain")
    private String domain;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "requirements", columnDefinition = "TEXT")
    private String requirements;

    @Column(name = "submission_method", length = 30)
    private String submissionMethod; // api, manual, email, pitch

    @Column(name = "typical_response_days")
    private Integer typicalResponseDays;

    @Column(name = "domain_authority")
    private Integer domainAuthority; // 0-100

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "supports_canonical")
    @Builder.Default
    private Boolean supportsCanonical = true;

    @Column(name = "api_endpoint", length = 500)
    private String apiEndpoint;

    @Column(name = "logo_url", length = 500)
    private String logoUrl;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = Map.of();

    @Column(name = "created_at")
    @Builder.Default
    private Instant createdAt = Instant.now();

    /**
     * Check if this is an API-based channel.
     */
    public boolean isApiChannel() {
        return "api".equals(submissionMethod);
    }

    /**
     * Check if this is a HARO-type channel.
     */
    public boolean isHaroChannel() {
        return "haro".equals(channelType);
    }

    /**
     * Check if manual submission is required.
     */
    public boolean requiresManualSubmission() {
        return "manual".equals(submissionMethod) || "email".equals(submissionMethod) || "pitch".equals(submissionMethod);
    }
}
