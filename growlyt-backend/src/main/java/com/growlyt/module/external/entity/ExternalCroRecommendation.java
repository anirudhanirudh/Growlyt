package com.growlyt.module.external.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

/**
 * Entity for External CRO Recommendations (BE-352).
 * Stores conversion rate optimization recommendations for external sites.
 */
@Entity
@Table(name = "external_cro_recommendations")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExternalCroRecommendation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "external_site_id", nullable = false)
    private UUID externalSiteId;

    @Column(name = "type", nullable = false, length = 100)
    private String type;

    @Column(name = "category", length = 100)
    private String category;

    @Column(name = "title", nullable = false, length = 500)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "impact_level", length = 50)
    private String impactLevel; // HIGH, MEDIUM, LOW

    @Column(name = "effort_level", length = 50)
    private String effortLevel; // HIGH, MEDIUM, LOW

    @Column(name = "status", length = 50)
    @Builder.Default
    private String status = "PENDING"; // PENDING, IN_PROGRESS, IMPLEMENTED, DISMISSED

    @Column(name = "implemented_at")
    private Instant implementedAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;
}
