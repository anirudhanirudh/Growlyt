package com.growlyt.module.content.entity;

import com.growlyt.module.organization.entity.Organization;
import io.hypersistence.utils.hibernate.type.array.ListArrayType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Keyword research task for async processing.
 */
@Entity
@Table(name = "keyword_research_tasks")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KeywordResearchTask {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Type(ListArrayType.class)
    @Column(name = "seed_keywords", columnDefinition = "text[]")
    @Builder.Default
    private List<String> seedKeywords = new ArrayList<>();

    @Type(ListArrayType.class)
    @Column(name = "competitor_urls", columnDefinition = "text[]")
    @Builder.Default
    private List<String> competitorUrls = new ArrayList<>();

    @Column
    @Builder.Default
    private String location = "United States";

    @Column
    @Builder.Default
    private String language = "en";

    @Column(name = "include_questions")
    @Builder.Default
    private Boolean includeQuestions = true;

    @Column(name = "include_related")
    @Builder.Default
    private Boolean includeRelated = true;

    @Column(name = "max_keywords")
    @Builder.Default
    private Integer maxKeywords = 500;

    @Column
    @Builder.Default
    private String status = "PENDING";

    @Column
    @Builder.Default
    private Integer progress = 0;

    @Column(name = "current_step")
    private String currentStep;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "keywords_found")
    @Builder.Default
    private Integer keywordsFound = 0;

    @Column(name = "clusters_created")
    @Builder.Default
    private Integer clustersCreated = 0;

    @Column(name = "processing_time_ms")
    private Integer processingTimeMs;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    // Status constants
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_IN_PROGRESS = "IN_PROGRESS";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_FAILED = "FAILED";

    // Business methods

    public void start() {
        this.status = STATUS_IN_PROGRESS;
        this.startedAt = Instant.now();
        this.progress = 0;
    }

    public void updateProgress(int progress, String currentStep) {
        this.progress = progress;
        this.currentStep = currentStep;
    }

    public void complete(int keywordsFound, int clustersCreated) {
        this.status = STATUS_COMPLETED;
        this.completedAt = Instant.now();
        this.keywordsFound = keywordsFound;
        this.clustersCreated = clustersCreated;
        this.progress = 100;

        if (startedAt != null) {
            this.processingTimeMs = (int) (completedAt.toEpochMilli() - startedAt.toEpochMilli());
        }
    }

    public void fail(String errorMessage) {
        this.status = STATUS_FAILED;
        this.completedAt = Instant.now();
        this.errorMessage = errorMessage;

        if (startedAt != null) {
            this.processingTimeMs = (int) (completedAt.toEpochMilli() - startedAt.toEpochMilli());
        }
    }

    public boolean isCompleted() {
        return STATUS_COMPLETED.equals(status);
    }

    public boolean isFailed() {
        return STATUS_FAILED.equals(status);
    }

    public boolean isInProgress() {
        return STATUS_IN_PROGRESS.equals(status);
    }
}
