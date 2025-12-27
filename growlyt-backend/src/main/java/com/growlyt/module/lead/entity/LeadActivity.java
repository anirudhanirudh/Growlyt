package com.growlyt.module.lead.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Lead activity tracking entity.
 */
@Entity
@Table(name = "lead_activities")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeadActivity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "lead_id", nullable = false)
    private UUID leadId;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "activity_type", nullable = false)
    private String activityType;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "activity_data", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> activityData = new HashMap<>();

    @Column(name = "page_url")
    private String pageUrl;

    @Column(name = "page_title")
    private String pageTitle;

    @Column(name = "content_id")
    private UUID contentId;

    @Column(name = "content_type")
    private String contentType;

    @Column(name = "session_id")
    private String sessionId;

    @Column(name = "ip_address")
    private String ipAddress;

    @Column(name = "user_agent")
    private String userAgent;

    @Column(name = "device_type")
    private String deviceType;

    @Column(name = "score_delta")
    @Builder.Default
    private Integer scoreDelta = 0;

    @Column(name = "created_at")
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }

    /**
     * Common activity types.
     */
    public static final String TYPE_PAGE_VIEW = "PAGE_VIEW";
    public static final String TYPE_FORM_SUBMIT = "FORM_SUBMIT";
    public static final String TYPE_EMAIL_OPEN = "EMAIL_OPEN";
    public static final String TYPE_EMAIL_CLICK = "EMAIL_CLICK";
    public static final String TYPE_EMAIL_REPLY = "EMAIL_REPLY";
    public static final String TYPE_CHAT_START = "CHAT_START";
    public static final String TYPE_CALL_MADE = "CALL_MADE";
    public static final String TYPE_MEETING_BOOKED = "MEETING_BOOKED";
    public static final String TYPE_DOWNLOAD = "DOWNLOAD";
    public static final String TYPE_VIDEO_WATCHED = "VIDEO_WATCHED";
    public static final String TYPE_SCORE_CHANGE = "SCORE_CHANGE";
    public static final String TYPE_STATUS_CHANGE = "STATUS_CHANGE";
    public static final String TYPE_TAG_ADDED = "TAG_ADDED";
    public static final String TYPE_TAG_REMOVED = "TAG_REMOVED";
    public static final String TYPE_NOTE_ADDED = "NOTE_ADDED";
    public static final String TYPE_ASSIGNED = "ASSIGNED";
    public static final String TYPE_NURTURE_ENROLLED = "NURTURE_ENROLLED";
    public static final String TYPE_NURTURE_EXITED = "NURTURE_EXITED";
}
