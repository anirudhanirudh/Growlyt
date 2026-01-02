package com.growlyt.module.differentiation.entity;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Agency partner client relationship entity.
 */
@Entity
@Table(name = "agency_partner_clients",
       uniqueConstraints = @UniqueConstraint(columnNames = {"agency_partner_id", "organization_id"}))
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgencyPartnerClient {

    public enum Status {
        ACTIVE, PAUSED, CHURNED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agency_partner_id", nullable = false)
    private AgencyPartner agencyPartner;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Column(name = "added_at")
    @Builder.Default
    private Instant addedAt = Instant.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "added_by")
    private User addedBy;

    @Column(name = "plan_override", length = 50)
    private String planOverride;

    @Column(name = "monthly_revenue", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal monthlyRevenue = BigDecimal.ZERO;

    @Column(name = "total_revenue", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal totalRevenue = BigDecimal.ZERO;

    @Column(name = "commission_rate_override", precision = 5, scale = 2)
    private BigDecimal commissionRateOverride;

    @Column(length = 50)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private Status status = Status.ACTIVE;

    @Column(name = "churned_at")
    private Instant churnedAt;

    @Column(name = "churn_reason", columnDefinition = "TEXT")
    private String churnReason;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    public void markChurned(String reason) {
        this.status = Status.CHURNED;
        this.churnedAt = Instant.now();
        this.churnReason = reason;
    }

    public BigDecimal getEffectiveCommissionRate() {
        return commissionRateOverride != null ? commissionRateOverride : agencyPartner.getCommissionRate();
    }
}
