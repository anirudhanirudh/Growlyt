package com.growlyt.module.enterprise.entity;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.user.entity.User;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Session log entity for tracking user sessions.
 */
@Entity
@Table(name = "session_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SessionLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Column(name = "session_id", nullable = false)
    private String sessionId;

    @Column(name = "started_at")
    @Builder.Default
    private Instant startedAt = Instant.now();

    @Column(name = "ended_at")
    private Instant endedAt;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @Column(name = "device_type", length = 30)
    private String deviceType;

    @Column(length = 50)
    private String browser;

    @Column(length = 50)
    private String os;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> location;

    @Column(name = "auth_method", length = 30)
    private String authMethod;

    @Column(name = "is_current")
    @Builder.Default
    private Boolean isCurrent = true;

    @Column(name = "terminated_reason", length = 50)
    private String terminatedReason;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    /**
     * End the session.
     */
    public void terminate(String reason) {
        this.endedAt = Instant.now();
        this.isCurrent = false;
        this.terminatedReason = reason;
    }

    /**
     * Check if session is still active.
     */
    public boolean isActive() {
        return isCurrent && endedAt == null;
    }

    /**
     * Get session duration in minutes.
     */
    public long getDurationMinutes() {
        Instant end = endedAt != null ? endedAt : Instant.now();
        return java.time.Duration.between(startedAt, end).toMinutes();
    }

    /**
     * Parse user agent to detect device info.
     */
    public void parseUserAgent() {
        if (userAgent == null) return;

        // Simple device type detection
        String ua = userAgent.toLowerCase();
        if (ua.contains("mobile") || ua.contains("android") || ua.contains("iphone")) {
            deviceType = "mobile";
        } else if (ua.contains("tablet") || ua.contains("ipad")) {
            deviceType = "tablet";
        } else {
            deviceType = "desktop";
        }

        // Simple browser detection
        if (ua.contains("chrome") && !ua.contains("edge")) {
            browser = "Chrome";
        } else if (ua.contains("firefox")) {
            browser = "Firefox";
        } else if (ua.contains("safari") && !ua.contains("chrome")) {
            browser = "Safari";
        } else if (ua.contains("edge")) {
            browser = "Edge";
        } else {
            browser = "Other";
        }

        // Simple OS detection
        if (ua.contains("windows")) {
            os = "Windows";
        } else if (ua.contains("mac os")) {
            os = "macOS";
        } else if (ua.contains("linux")) {
            os = "Linux";
        } else if (ua.contains("android")) {
            os = "Android";
        } else if (ua.contains("iphone") || ua.contains("ipad")) {
            os = "iOS";
        } else {
            os = "Other";
        }
    }
}
