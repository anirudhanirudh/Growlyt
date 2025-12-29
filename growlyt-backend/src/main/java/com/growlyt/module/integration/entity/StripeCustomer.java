package com.growlyt.module.integration.entity;

import com.growlyt.module.organization.entity.Organization;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Entity mapping Growlyt organizations to Stripe customers.
 */
@Entity
@Table(name = "stripe_customers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StripeCustomer {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false, unique = true)
    private Organization organization;

    @Column(name = "stripe_customer_id", nullable = false, unique = true, length = 255)
    private String stripeCustomerId;

    @Column(length = 255)
    private String email;

    @Column(length = 255)
    private String name;

    @Column(name = "default_payment_method_id", length = 255)
    private String defaultPaymentMethodId;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = new HashMap<>();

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
     * Check if the customer has a default payment method.
     */
    public boolean hasPaymentMethod() {
        return defaultPaymentMethodId != null && !defaultPaymentMethodId.isEmpty();
    }
}
