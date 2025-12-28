package com.growlyt.module.cro.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

/**
 * User session recording.
 */
@Entity
@Table(name = "session_recordings")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionRecording {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "website_id", nullable = false)
    private UUID websiteId;

    @Column(name = "visitor_id", nullable = false)
    private String visitorId;

    @Column(name = "session_id", nullable = false)
    private String sessionId;

    @Column(name = "started_at", nullable = false)
    private Instant startedAt;

    @Column(name = "ended_at")
    private Instant endedAt;

    @Column(name = "duration_seconds")
    private Integer durationSeconds;

    @Column(name = "page_count")
    @Builder.Default
    private Integer pageCount = 1;

    @Column(name = "entry_page")
    private String entryPage;

    @Column(name = "exit_page")
    private String exitPage;

    @Enumerated(EnumType.STRING)
    @Column(name = "device_type")
    private DeviceType deviceType;

    private String browser;

    private String os;

    private String country;

    private String city;

    @Builder.Default
    private Boolean converted = false;

    @Column(name = "conversion_value")
    private BigDecimal conversionValue;

    @Column(name = "frustration_score")
    @Builder.Default
    private Integer frustrationScore = 0;

    @Column(name = "is_starred")
    @Builder.Default
    private Boolean isStarred = false;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private List<String> tags = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = new HashMap<>();

    @Column(name = "created_at")
    private Instant createdAt;

    @OneToMany(mappedBy = "recording", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sequenceNumber ASC")
    @Builder.Default
    private List<SessionEvent> events = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }

    /**
     * Add a tag if not already present.
     */
    public void addTag(String tag) {
        if (tags == null) {
            tags = new ArrayList<>();
        }
        if (!tags.contains(tag)) {
            tags.add(tag);
        }
    }

    /**
     * Remove a tag.
     */
    public void removeTag(String tag) {
        if (tags != null) {
            tags.remove(tag);
        }
    }

    /**
     * Calculate frustration score based on events.
     */
    public void calculateFrustrationScore() {
        if (events == null || events.isEmpty()) {
            frustrationScore = 0;
            return;
        }

        int score = 0;
        int rageClicks = 0;
        int errors = 0;
        int rapidBackForth = 0;

        SessionEvent prevEvent = null;
        for (SessionEvent event : events) {
            if (event.getEventType() == SessionEventType.ERROR) {
                errors++;
            }
            if (event.getEventType() == SessionEventType.CLICK && prevEvent != null) {
                if (prevEvent.getEventType() == SessionEventType.CLICK) {
                    int timeDiff = event.getTimestampOffset() - prevEvent.getTimestampOffset();
                    if (timeDiff < 500) {
                        rageClicks++;
                    }
                }
            }
            prevEvent = event;
        }

        score += errors * 10;
        score += rageClicks * 5;
        score += rapidBackForth * 3;

        frustrationScore = Math.min(100, score);
    }
}
