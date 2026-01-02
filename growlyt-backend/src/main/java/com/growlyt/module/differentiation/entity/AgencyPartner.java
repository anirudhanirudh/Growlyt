package com.growlyt.module.differentiation.entity;

import com.growlyt.module.user.entity.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Agency partner program registration entity.
 */
@Entity
@Table(name = "agency_partners")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgencyPartner {

    public enum Tier {
        STARTER, PROFESSIONAL, PREMIUM, ENTERPRISE
    }

    public enum CommissionType {
        PERCENTAGE, FLAT
    }

    public enum Status {
        PENDING, APPROVED, ACTIVE, SUSPENDED, TERMINATED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "company_name", nullable = false)
    private String companyName;

    @Column(name = "contact_name", nullable = false)
    private String contactName;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(length = 50)
    private String phone;

    @Column(length = 500)
    private String website;

    // Address
    @Column(name = "address_line1")
    private String addressLine1;

    @Column(name = "address_line2")
    private String addressLine2;

    @Column(length = 100)
    private String city;

    @Column(length = 100)
    private String state;

    @Column(length = 100)
    private String country;

    @Column(name = "postal_code", length = 20)
    private String postalCode;

    // Tier & Commission
    @Column(length = 50)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private Tier tier = Tier.STARTER;

    @Column(name = "commission_type", length = 50)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private CommissionType commissionType = CommissionType.PERCENTAGE;

    @Column(name = "commission_rate", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal commissionRate = new BigDecimal("30.00");

    // White Label
    @Column(name = "white_label_enabled")
    @Builder.Default
    private Boolean whiteLabelEnabled = false;

    @Column(name = "white_label_config_id")
    private UUID whiteLabelConfigId;

    // Limits
    @Column(name = "max_clients")
    @Builder.Default
    private Integer maxClients = 10;

    // Payment
    @Column(name = "payment_method", length = 50)
    private String paymentMethod;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "payment_details", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> paymentDetails = Map.of();

    // Stats
    @Column(name = "total_clients")
    @Builder.Default
    private Integer totalClients = 0;

    @Column(name = "total_revenue_generated", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal totalRevenueGenerated = BigDecimal.ZERO;

    @Column(name = "total_commission_earned", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal totalCommissionEarned = BigDecimal.ZERO;

    @Column(name = "total_commission_paid", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal totalCommissionPaid = BigDecimal.ZERO;

    // Status
    @Column(length = 50)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private Status status = Status.PENDING;

    @Column(name = "approved_at")
    private Instant approvedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private User approvedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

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

    public void approve(User approvedBy) {
        this.status = Status.APPROVED;
        this.approvedAt = Instant.now();
        this.approvedBy = approvedBy;
    }

    public void activate() {
        this.status = Status.ACTIVE;
    }

    public BigDecimal getPendingCommission() {
        return totalCommissionEarned.subtract(totalCommissionPaid);
    }
}
