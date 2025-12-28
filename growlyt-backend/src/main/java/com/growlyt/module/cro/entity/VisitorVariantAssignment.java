package com.growlyt.module.cro.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

/**
 * Tracks visitor-to-variant assignments for consistent experience.
 */
@Entity
@Table(name = "visitor_variant_assignments",
       uniqueConstraints = @UniqueConstraint(columnNames = {"experiment_id", "visitor_id"}))
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VisitorVariantAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "experiment_id", nullable = false)
    private UUID experimentId;

    @Column(name = "visitor_id", nullable = false)
    private String visitorId;

    @Column(name = "variant_id", nullable = false)
    private UUID variantId;

    @Column(name = "assigned_at")
    private Instant assignedAt;

    @PrePersist
    protected void onCreate() {
        assignedAt = Instant.now();
    }
}
