package com.growlyt.module.lead.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

/**
 * Email template entity.
 */
@Entity
@Table(name = "email_templates")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String subject;

    @Column(name = "preview_text")
    private String previewText;

    @Column(name = "html_content", nullable = false, columnDefinition = "text")
    private String htmlContent;

    @Column(name = "text_content", columnDefinition = "text")
    private String textContent;

    @Column(name = "template_type")
    @Builder.Default
    private String templateType = "CUSTOM";

    @Column(name = "available_variables", columnDefinition = "text[]")
    @JdbcTypeCode(SqlTypes.ARRAY)
    @Builder.Default
    private List<String> availableVariables = Arrays.asList(
        "first_name", "last_name", "email", "company", "job_title",
        "unsubscribe_link", "view_in_browser_link", "current_year", "organization_name"
    );

    @Column(name = "test_email_sent_to")
    private String testEmailSentTo;

    @Column(name = "test_email_sent_at")
    private Instant testEmailSentAt;

    @Column(name = "send_count")
    @Builder.Default
    private Integer sendCount = 0;

    @Column(name = "open_count")
    @Builder.Default
    private Integer openCount = 0;

    @Column(name = "click_count")
    @Builder.Default
    private Integer clickCount = 0;

    @Column(name = "open_rate", precision = 5, scale = 4)
    private BigDecimal openRate;

    @Column(name = "click_rate", precision = 5, scale = 4)
    private BigDecimal clickRate;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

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
     * Increment send count.
     */
    public void incrementSendCount() {
        this.sendCount = (this.sendCount != null ? this.sendCount : 0) + 1;
    }

    /**
     * Increment open count and recalculate rate.
     */
    public void incrementOpenCount() {
        this.openCount = (this.openCount != null ? this.openCount : 0) + 1;
        recalculateRates();
    }

    /**
     * Increment click count and recalculate rate.
     */
    public void incrementClickCount() {
        this.clickCount = (this.clickCount != null ? this.clickCount : 0) + 1;
        recalculateRates();
    }

    private void recalculateRates() {
        int sends = this.sendCount != null ? this.sendCount : 0;
        if (sends > 0) {
            int opens = this.openCount != null ? this.openCount : 0;
            int clicks = this.clickCount != null ? this.clickCount : 0;
            this.openRate = BigDecimal.valueOf((double) opens / sends);
            this.clickRate = BigDecimal.valueOf((double) clicks / sends);
        }
    }

    /**
     * Common template types.
     */
    public static final String TYPE_CUSTOM = "CUSTOM";
    public static final String TYPE_WELCOME = "WELCOME";
    public static final String TYPE_FOLLOW_UP = "FOLLOW_UP";
    public static final String TYPE_RE_ENGAGEMENT = "RE_ENGAGEMENT";
    public static final String TYPE_PROMOTIONAL = "PROMOTIONAL";
    public static final String TYPE_TRANSACTIONAL = "TRANSACTIONAL";
}
