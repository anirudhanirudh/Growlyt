package com.growlyt.module.billing.entity;

import com.growlyt.module.organization.entity.Organization;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

/**
 * Invoice entity for cached Stripe invoice data.
 */
@Entity
@Table(name = "invoices")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Column(name = "stripe_invoice_id", unique = true, nullable = false)
    private String stripeInvoiceId;

    @Column(name = "stripe_subscription_id")
    private String stripeSubscriptionId;

    @Column(name = "amount_due", nullable = false)
    private Integer amountDue;

    @Column(name = "amount_paid", nullable = false)
    private Integer amountPaid;

    @Column(length = 3)
    @Builder.Default
    private String currency = "usd";

    @Column(nullable = false, length = 50)
    private String status;

    @Column(name = "invoice_pdf_url")
    private String invoicePdfUrl;

    @Column(name = "hosted_invoice_url")
    private String hostedInvoiceUrl;

    @Column(name = "period_start")
    private Instant periodStart;

    @Column(name = "period_end")
    private Instant periodEnd;

    @Column(name = "paid_at")
    private Instant paidAt;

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
     * Check if the invoice has been paid.
     */
    public boolean isPaid() {
        return "paid".equals(status) || paidAt != null;
    }

    /**
     * Get the amount due in dollars.
     */
    public double getAmountDueInDollars() {
        return amountDue / 100.0;
    }

    /**
     * Get the amount paid in dollars.
     */
    public double getAmountPaidInDollars() {
        return amountPaid / 100.0;
    }
}
