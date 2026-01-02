package com.growlyt.module.agency.entity;

import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

/**
 * AgencyBilling entity for monthly billing records.
 */
@Entity
@Table(name = "agency_billing")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgencyBilling {

    public enum Status {
        PENDING("pending"),
        PAID("paid"),
        OVERDUE("overdue"),
        FAILED("failed");

        private final String value;

        Status(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        public static Status fromValue(String value) {
            for (Status status : values()) {
                if (status.value.equals(value)) {
                    return status;
                }
            }
            throw new IllegalArgumentException("Unknown billing status: " + value);
        }
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agency_id", nullable = false)
    private Agency agency;

    @Column(name = "billing_month", nullable = false)
    private LocalDate billingMonth;

    @Column(name = "wholesale_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal wholesaleAmount;

    @Column(name = "retail_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal retailAmount;

    @Column(name = "margin_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal marginAmount;

    @Type(JsonType.class)
    @Column(name = "client_breakdown", columnDefinition = "jsonb", nullable = false)
    private Map<String, Object> clientBreakdown;

    @Column(name = "stripe_invoice_id")
    private String stripeInvoiceId;

    @Column(length = 30)
    @Builder.Default
    private String status = "pending";

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "paid_at")
    private Instant paidAt;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    /**
     * Get status as enum.
     */
    public Status getStatusEnum() {
        return Status.fromValue(status);
    }

    /**
     * Set status from enum.
     */
    public void setStatusEnum(Status statusEnum) {
        this.status = statusEnum.getValue();
    }

    /**
     * Mark as paid.
     */
    public void markPaid(String stripeInvoiceId) {
        this.status = Status.PAID.getValue();
        this.stripeInvoiceId = stripeInvoiceId;
        this.paidAt = Instant.now();
    }

    /**
     * Mark as overdue.
     */
    public void markOverdue() {
        this.status = Status.OVERDUE.getValue();
    }

    /**
     * Mark as failed.
     */
    public void markFailed(String note) {
        this.status = Status.FAILED.getValue();
        this.notes = note;
    }

    /**
     * Calculate margin percentage.
     */
    public BigDecimal getMarginPercentage() {
        if (retailAmount.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return marginAmount.divide(retailAmount, 4, java.math.RoundingMode.HALF_UP)
                          .multiply(new BigDecimal("100"));
    }

    /**
     * Check if the billing is overdue.
     */
    public boolean isOverdue() {
        return "pending".equals(status) &&
               dueDate != null &&
               LocalDate.now().isAfter(dueDate);
    }
}
