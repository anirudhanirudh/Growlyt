package com.growlyt.module.distribution.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Newsletter send history with delivery and engagement analytics.
 */
@Entity
@Table(name = "newsletter_sends")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NewsletterSend {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "newsletter_id", nullable = false)
    private UUID newsletterId;

    @Column(name = "platform_campaign_id")
    private String platformCampaignId;

    @Column(name = "sent_at")
    @Builder.Default
    private Instant sentAt = Instant.now();

    @Column(name = "recipient_count")
    private Integer recipientCount;

    @Column(name = "delivered")
    @Builder.Default
    private Integer delivered = 0;

    @Column(name = "bounced")
    @Builder.Default
    private Integer bounced = 0;

    @Column(name = "opened")
    @Builder.Default
    private Integer opened = 0;

    @Column(name = "unique_opens")
    @Builder.Default
    private Integer uniqueOpens = 0;

    @Column(name = "clicked")
    @Builder.Default
    private Integer clicked = 0;

    @Column(name = "unique_clicks")
    @Builder.Default
    private Integer uniqueClicks = 0;

    @Column(name = "unsubscribed")
    @Builder.Default
    private Integer unsubscribed = 0;

    @Column(name = "spam_reports")
    @Builder.Default
    private Integer spamReports = 0;

    @Column(name = "open_rate", precision = 5, scale = 4)
    private BigDecimal openRate;

    @Column(name = "click_rate", precision = 5, scale = 4)
    private BigDecimal clickRate;

    @Column(name = "click_to_open_rate", precision = 5, scale = 4)
    private BigDecimal clickToOpenRate;

    @Column(name = "bounce_rate", precision = 5, scale = 4)
    private BigDecimal bounceRate;

    @Column(name = "unsubscribe_rate", precision = 5, scale = 4)
    private BigDecimal unsubscribeRate;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "link_clicks", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> linkClicks = new ArrayList<>(); // [{url, clicks}]

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = Map.of();

    @Column(name = "created_at")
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
     * Calculate all rates.
     */
    public void calculateRates() {
        if (delivered != null && delivered > 0) {
            this.openRate = uniqueOpens != null ?
                    BigDecimal.valueOf(uniqueOpens).divide(BigDecimal.valueOf(delivered), 4, RoundingMode.HALF_UP) :
                    BigDecimal.ZERO;
            this.clickRate = uniqueClicks != null ?
                    BigDecimal.valueOf(uniqueClicks).divide(BigDecimal.valueOf(delivered), 4, RoundingMode.HALF_UP) :
                    BigDecimal.ZERO;
            this.unsubscribeRate = unsubscribed != null ?
                    BigDecimal.valueOf(unsubscribed).divide(BigDecimal.valueOf(delivered), 4, RoundingMode.HALF_UP) :
                    BigDecimal.ZERO;
        }

        if (recipientCount != null && recipientCount > 0) {
            this.bounceRate = bounced != null ?
                    BigDecimal.valueOf(bounced).divide(BigDecimal.valueOf(recipientCount), 4, RoundingMode.HALF_UP) :
                    BigDecimal.ZERO;
        }

        if (uniqueOpens != null && uniqueOpens > 0 && uniqueClicks != null) {
            this.clickToOpenRate = BigDecimal.valueOf(uniqueClicks)
                    .divide(BigDecimal.valueOf(uniqueOpens), 4, RoundingMode.HALF_UP);
        }
    }

    /**
     * Update metrics from platform data.
     */
    public void updateMetrics(int delivered, int bounced, int opened, int uniqueOpens,
                              int clicked, int uniqueClicks, int unsubscribed, int spamReports) {
        this.delivered = delivered;
        this.bounced = bounced;
        this.opened = opened;
        this.uniqueOpens = uniqueOpens;
        this.clicked = clicked;
        this.uniqueClicks = uniqueClicks;
        this.unsubscribed = unsubscribed;
        this.spamReports = spamReports;
        calculateRates();
    }
}
