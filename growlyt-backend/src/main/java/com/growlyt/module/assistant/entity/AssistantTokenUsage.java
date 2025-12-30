package com.growlyt.module.assistant.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Entity for tracking daily token usage per user and model.
 */
@Entity
@Table(name = "assistant_token_usage")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssistantTokenUsage {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "usage_date", nullable = false)
    private LocalDate usageDate;

    @Column(name = "model", length = 100, nullable = false)
    private String model;

    @Column(name = "input_tokens")
    @Builder.Default
    private Integer inputTokens = 0;

    @Column(name = "output_tokens")
    @Builder.Default
    private Integer outputTokens = 0;

    @Column(name = "total_tokens")
    @Builder.Default
    private Integer totalTokens = 0;

    @Column(name = "message_count")
    @Builder.Default
    private Integer messageCount = 0;

    @Column(name = "estimated_cost_usd", precision = 10, scale = 6)
    @Builder.Default
    private BigDecimal estimatedCostUsd = BigDecimal.ZERO;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * Add token usage to this record.
     */
    public void addUsage(int inputTokens, int outputTokens) {
        this.inputTokens += inputTokens;
        this.outputTokens += outputTokens;
        this.totalTokens += (inputTokens + outputTokens);
        this.messageCount++;
        calculateCost();
    }

    /**
     * Calculate estimated cost based on model.
     */
    private void calculateCost() {
        // Pricing per 1M tokens (as of late 2024)
        BigDecimal inputRate;
        BigDecimal outputRate;

        if (model.contains("claude-3-5-sonnet") || model.contains("claude-3.5-sonnet")) {
            inputRate = new BigDecimal("3.00");
            outputRate = new BigDecimal("15.00");
        } else if (model.contains("claude-3-opus")) {
            inputRate = new BigDecimal("15.00");
            outputRate = new BigDecimal("75.00");
        } else if (model.contains("gpt-4-turbo") || model.contains("gpt-4o")) {
            inputRate = new BigDecimal("10.00");
            outputRate = new BigDecimal("30.00");
        } else if (model.contains("gpt-4")) {
            inputRate = new BigDecimal("30.00");
            outputRate = new BigDecimal("60.00");
        } else {
            // Default rates
            inputRate = new BigDecimal("5.00");
            outputRate = new BigDecimal("15.00");
        }

        BigDecimal inputCost = inputRate.multiply(new BigDecimal(inputTokens)).divide(new BigDecimal("1000000"), 6, java.math.RoundingMode.HALF_UP);
        BigDecimal outputCost = outputRate.multiply(new BigDecimal(outputTokens)).divide(new BigDecimal("1000000"), 6, java.math.RoundingMode.HALF_UP);
        this.estimatedCostUsd = inputCost.add(outputCost);
    }
}
