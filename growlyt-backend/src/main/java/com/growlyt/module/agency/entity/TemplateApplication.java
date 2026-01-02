package com.growlyt.module.agency.entity;

import com.growlyt.module.user.entity.User;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * TemplateApplication entity tracking template usage on clients.
 */
@Entity
@Table(name = "template_applications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TemplateApplication {

    public enum Status {
        APPLIED("applied"),
        MODIFIED("modified"),
        REMOVED("removed"),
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
            throw new IllegalArgumentException("Unknown status: " + value);
        }
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "template_id", nullable = false)
    private AgencyTemplate template;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private AgencyClient client;

    @Column(name = "applied_at")
    @Builder.Default
    private Instant appliedAt = Instant.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "applied_by")
    private User appliedBy;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> customizations = new HashMap<>();

    @Column(length = 30)
    @Builder.Default
    private String status = "applied";

    @Type(JsonType.class)
    @Column(name = "result_summary", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> resultSummary = new HashMap<>();

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = new HashMap<>();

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
     * Mark as modified.
     */
    public void markModified() {
        this.status = Status.MODIFIED.getValue();
    }

    /**
     * Mark as removed.
     */
    public void markRemoved() {
        this.status = Status.REMOVED.getValue();
    }

    /**
     * Mark as failed.
     */
    public void markFailed(String errorMessage) {
        this.status = Status.FAILED.getValue();
        this.resultSummary.put("error", errorMessage);
    }
}
