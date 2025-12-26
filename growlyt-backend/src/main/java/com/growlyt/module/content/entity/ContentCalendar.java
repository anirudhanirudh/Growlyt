package com.growlyt.module.content.entity;

import com.growlyt.module.organization.entity.Organization;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

/**
 * Content calendar entry for scheduling content publication.
 */
@Entity
@Table(name = "content_calendar")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContentCalendar {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "article_id")
    private Article article;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "brief_id")
    private ContentBrief brief;

    @Column(name = "scheduled_date", nullable = false)
    private LocalDate scheduledDate;

    @Column(name = "scheduled_time")
    private LocalTime scheduledTime;

    @Column
    @Builder.Default
    private String timezone = "UTC";

    @Column
    @Builder.Default
    private String status = "SCHEDULED";

    @Column(name = "auto_publish")
    @Builder.Default
    private Boolean autoPublish = false;

    @Column(name = "auto_generate")
    @Builder.Default
    private Boolean autoGenerate = false;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    // Status constants
    public static final String STATUS_SCHEDULED = "SCHEDULED";
    public static final String STATUS_DRAFT_DUE = "DRAFT_DUE";
    public static final String STATUS_REVIEW_DUE = "REVIEW_DUE";
    public static final String STATUS_PUBLISHED = "PUBLISHED";
    public static final String STATUS_MISSED = "MISSED";

    // Business methods

    public void markPublished() {
        this.status = STATUS_PUBLISHED;
    }

    public void markMissed() {
        this.status = STATUS_MISSED;
    }

    public void markDraftDue() {
        this.status = STATUS_DRAFT_DUE;
    }

    public boolean isOverdue() {
        if (STATUS_PUBLISHED.equals(status) || STATUS_MISSED.equals(status)) {
            return false;
        }
        LocalDate today = LocalDate.now();
        return scheduledDate.isBefore(today);
    }

    public boolean isDueToday() {
        return scheduledDate.equals(LocalDate.now());
    }

    public boolean hasContent() {
        return article != null || brief != null;
    }
}
