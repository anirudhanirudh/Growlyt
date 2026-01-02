package com.growlyt.module.agency.entity;

import com.growlyt.module.organization.entity.Organization;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Agency entity representing a white-label agency account.
 */
@Entity
@Table(name = "agencies")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Agency {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false, unique = true)
    private Organization organization;

    @Column(name = "agency_name", nullable = false)
    private String agencyName;

    @Column(name = "agency_slug", nullable = false, unique = true, length = 100)
    private String agencySlug;

    @Column(name = "max_clients")
    @Builder.Default
    private Integer maxClients = 10;

    @Column(name = "current_clients")
    @Builder.Default
    private Integer currentClients = 0;

    @Column(name = "wholesale_discount", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal wholesaleDiscount = new BigDecimal("0.40");

    @Column(name = "is_verified")
    @Builder.Default
    private Boolean isVerified = false;

    @Column(name = "verification_date")
    private Instant verificationDate;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> settings = new HashMap<>();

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

    /**
     * Check if the agency can add more clients.
     */
    public boolean canAddClient() {
        return currentClients < maxClients;
    }

    /**
     * Get remaining client slots.
     */
    public int getRemainingSlots() {
        return Math.max(0, maxClients - currentClients);
    }

    /**
     * Calculate wholesale price from retail price.
     */
    public BigDecimal calculateWholesalePrice(BigDecimal retailPrice) {
        return retailPrice.multiply(BigDecimal.ONE.subtract(wholesaleDiscount));
    }

    /**
     * Get the subdomain URL for the agency.
     */
    public String getSubdomainUrl(String baseDomain) {
        return String.format("https://%s.%s", agencySlug, baseDomain);
    }
}
