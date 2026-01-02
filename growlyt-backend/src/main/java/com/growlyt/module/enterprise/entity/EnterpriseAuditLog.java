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
 * Enterprise audit log entity for comprehensive activity tracking.
 */
@Entity
@Table(name = "enterprise_audit_log")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EnterpriseAuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "user_email")
    private String userEmail;

    @Column(nullable = false, length = 100)
    private String action;

    @Column(name = "resource_type", nullable = false, length = 50)
    private String resourceType;

    @Column(name = "resource_id")
    private UUID resourceId;

    @Column(name = "resource_name")
    private String resourceName;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> changes;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = Map.of();

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @Column(name = "session_id")
    private String sessionId;

    @Builder.Default
    private Boolean success = true;

    @Column(name = "failure_reason", columnDefinition = "text")
    private String failureReason;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    /**
     * Create a success log entry.
     */
    public static EnterpriseAuditLog success(Organization org, User user, String action,
                                              String resourceType, UUID resourceId) {
        return EnterpriseAuditLog.builder()
                .organization(org)
                .user(user)
                .userEmail(user != null ? user.getEmail() : null)
                .action(action)
                .resourceType(resourceType)
                .resourceId(resourceId)
                .success(true)
                .build();
    }

    /**
     * Create a failure log entry.
     */
    public static EnterpriseAuditLog failure(Organization org, User user, String action,
                                              String resourceType, String reason) {
        return EnterpriseAuditLog.builder()
                .organization(org)
                .user(user)
                .userEmail(user != null ? user.getEmail() : null)
                .action(action)
                .resourceType(resourceType)
                .success(false)
                .failureReason(reason)
                .build();
    }

    /**
     * Set the request context.
     */
    public EnterpriseAuditLog withContext(String ipAddress, String userAgent, String sessionId) {
        this.ipAddress = ipAddress;
        this.userAgent = userAgent;
        this.sessionId = sessionId;
        return this;
    }

    /**
     * Set the changes map.
     */
    public EnterpriseAuditLog withChanges(Map<String, Object> changes) {
        this.changes = changes;
        return this;
    }

    /**
     * Set metadata.
     */
    public EnterpriseAuditLog withMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
        return this;
    }
}
