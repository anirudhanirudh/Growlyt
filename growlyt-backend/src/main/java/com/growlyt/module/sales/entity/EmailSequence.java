package com.growlyt.module.sales.entity;

import com.growlyt.module.organization.entity.Organization;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Email sequence entity for automated email outreach.
 */
@Entity
@Table(name = "email_sequences")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailSequence {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    // Sequence Info
    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "sequence_type")
    @Builder.Default
    private String sequenceType = "COLD_OUTREACH";

    // Steps (stored as JSONB array)
    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb", nullable = false)
    @Builder.Default
    private List<Map<String, Object>> steps = new ArrayList<>();

    // Settings
    @Type(JsonType.class)
    @Column(name = "send_window", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> sendWindow = Map.of();

    @Column
    @Builder.Default
    private String timezone = "America/New_York";

    @Column(name = "stop_on_reply")
    @Builder.Default
    private Boolean stopOnReply = true;

    @Column(name = "stop_on_meeting_booked")
    @Builder.Default
    private Boolean stopOnMeetingBooked = true;

    // Status
    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    // Performance
    @Column(name = "enrollments_count")
    @Builder.Default
    private Integer enrollmentsCount = 0;

    @Column(name = "emails_sent")
    @Builder.Default
    private Integer emailsSent = 0;

    @Column(name = "open_rate", precision = 5, scale = 4)
    private BigDecimal openRate;

    @Column(name = "reply_rate", precision = 5, scale = 4)
    private BigDecimal replyRate;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    // Business methods

    public int getStepCount() {
        return steps != null ? steps.size() : 0;
    }

    public Map<String, Object> getStep(int stepNumber) {
        if (steps == null || stepNumber < 1 || stepNumber > steps.size()) {
            return null;
        }
        return steps.get(stepNumber - 1);
    }

    public void incrementEnrollments() {
        this.enrollmentsCount = (this.enrollmentsCount != null ? this.enrollmentsCount : 0) + 1;
    }

    public void incrementEmailsSent() {
        this.emailsSent = (this.emailsSent != null ? this.emailsSent : 0) + 1;
    }

    public void updateOpenRate(int totalOpened, int totalSent) {
        if (totalSent > 0) {
            this.openRate = BigDecimal.valueOf(totalOpened)
                    .divide(BigDecimal.valueOf(totalSent), 4, java.math.RoundingMode.HALF_UP);
        }
    }

    public void updateReplyRate(int totalReplied, int totalSent) {
        if (totalSent > 0) {
            this.replyRate = BigDecimal.valueOf(totalReplied)
                    .divide(BigDecimal.valueOf(totalSent), 4, java.math.RoundingMode.HALF_UP);
        }
    }
}
