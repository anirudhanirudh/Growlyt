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
 * AgencyAuditLog entity for tracking agency-related actions.
 */
@Entity
@Table(name = "agency_audit_log")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgencyAuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agency_id", nullable = false)
    private Agency agency;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id")
    private AgencyClient client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false, length = 100)
    private String action;

    @Column(name = "resource_type", length = 50)
    private String resourceType;

    @Column(name = "resource_id")
    private UUID resourceId;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> details = new HashMap<>();

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @Type(JsonType.class)
    @Column(name = "impersonation_context", columnDefinition = "jsonb")
    private Map<String, Object> impersonationContext;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    /**
     * Check if action was performed during impersonation.
     */
    public boolean wasImpersonating() {
        return impersonationContext != null && !impersonationContext.isEmpty();
    }

    /**
     * Create a log entry for client creation.
     */
    public static AgencyAuditLog clientCreated(Agency agency, AgencyClient client, User user,
                                                String ipAddress, String userAgent) {
        return AgencyAuditLog.builder()
                .agency(agency)
                .client(client)
                .user(user)
                .action("CLIENT_CREATED")
                .resourceType("AgencyClient")
                .resourceId(client.getId())
                .details(Map.of(
                    "clientName", client.getClientName(),
                    "plan", client.getPlanTier()
                ))
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .build();
    }

    /**
     * Create a log entry for impersonation start.
     */
    public static AgencyAuditLog impersonationStarted(Agency agency, AgencyClient client, User user,
                                                       String ipAddress, String userAgent) {
        return AgencyAuditLog.builder()
                .agency(agency)
                .client(client)
                .user(user)
                .action("IMPERSONATION_STARTED")
                .resourceType("AgencyClient")
                .resourceId(client.getId())
                .details(Map.of("clientName", client.getClientName()))
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .build();
    }

    /**
     * Create a log entry for impersonation end.
     */
    public static AgencyAuditLog impersonationEnded(Agency agency, AgencyClient client, User user,
                                                     int actionsPerformed, String ipAddress, String userAgent) {
        return AgencyAuditLog.builder()
                .agency(agency)
                .client(client)
                .user(user)
                .action("IMPERSONATION_ENDED")
                .resourceType("AgencyClient")
                .resourceId(client.getId())
                .details(Map.of(
                    "clientName", client.getClientName(),
                    "actionsPerformed", actionsPerformed
                ))
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .build();
    }

    /**
     * Create a log entry for template application.
     */
    public static AgencyAuditLog templateApplied(Agency agency, AgencyClient client, AgencyTemplate template,
                                                  User user, String ipAddress, String userAgent) {
        return AgencyAuditLog.builder()
                .agency(agency)
                .client(client)
                .user(user)
                .action("TEMPLATE_APPLIED")
                .resourceType("AgencyTemplate")
                .resourceId(template.getId())
                .details(Map.of(
                    "templateName", template.getName(),
                    "templateType", template.getTemplateType(),
                    "clientName", client.getClientName()
                ))
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .build();
    }
}
