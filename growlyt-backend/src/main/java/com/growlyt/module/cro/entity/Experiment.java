package com.growlyt.module.cro.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

/**
 * A/B test experiment entity.
 */
@Entity
@Table(name = "experiments")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Experiment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "website_id", nullable = false)
    private UUID websiteId;

    @Column(nullable = false)
    private String name;

    private String description;

    private String hypothesis;

    @Enumerated(EnumType.STRING)
    @Column(name = "experiment_type", nullable = false)
    @Builder.Default
    private ExperimentType experimentType = ExperimentType.AB;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "target_pages", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> targetPages = new ArrayList<>();

    @Column(name = "target_element")
    private String targetElement;

    @Column(name = "traffic_allocation")
    @Builder.Default
    private Integer trafficAllocation = 100;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private ExperimentStatus status = ExperimentStatus.DRAFT;

    @Column(name = "start_date")
    private Instant startDate;

    @Column(name = "end_date")
    private Instant endDate;

    @Column(name = "min_sample_size")
    @Builder.Default
    private Integer minSampleSize = 1000;

    @Column(name = "confidence_level")
    @Builder.Default
    private BigDecimal confidenceLevel = new BigDecimal("0.95");

    @Column(name = "primary_metric", nullable = false)
    @Builder.Default
    private String primaryMetric = "conversions";

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "secondary_metrics", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> secondaryMetrics = new ArrayList<>();

    @Column(name = "winner_variant_id")
    private UUID winnerVariantId;

    @Column(name = "auto_winner")
    @Builder.Default
    private Boolean autoWinner = false;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @Column(name = "created_by")
    private UUID createdBy;

    @OneToMany(mappedBy = "experiment", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ExperimentVariant> variants = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * Add a variant to this experiment.
     */
    public void addVariant(ExperimentVariant variant) {
        variants.add(variant);
        variant.setExperiment(this);
    }

    /**
     * Remove a variant from this experiment.
     */
    public void removeVariant(ExperimentVariant variant) {
        variants.remove(variant);
        variant.setExperiment(null);
    }

    /**
     * Check if the experiment can be started.
     */
    public boolean canStart() {
        if (status != ExperimentStatus.DRAFT && status != ExperimentStatus.PAUSED) {
            return false;
        }
        if (variants.size() < 2) {
            return false;
        }
        boolean hasControl = variants.stream().anyMatch(ExperimentVariant::getIsControl);
        if (!hasControl) {
            return false;
        }
        int totalWeight = variants.stream().mapToInt(ExperimentVariant::getTrafficWeight).sum();
        return totalWeight == 100;
    }

    /**
     * Check if the experiment can be stopped.
     */
    public boolean canStop() {
        return status == ExperimentStatus.RUNNING;
    }

    /**
     * Check if a winner can be declared.
     */
    public boolean canDeclareWinner() {
        return status == ExperimentStatus.RUNNING || status == ExperimentStatus.PAUSED;
    }
}
