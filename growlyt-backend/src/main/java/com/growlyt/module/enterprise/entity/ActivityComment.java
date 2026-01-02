package com.growlyt.module.enterprise.entity;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.user.entity.User;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Activity comment entity for team collaboration.
 */
@Entity
@Table(name = "activity_comments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActivityComment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Column(name = "resource_type", nullable = false, length = 50)
    private String resourceType;

    @Column(name = "resource_id", nullable = false)
    private UUID resourceId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, columnDefinition = "text")
    private String content;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private ActivityComment parent;

    @Type(JsonType.class)
    @Column(name = "mentioned_users", columnDefinition = "jsonb")
    @Builder.Default
    private List<UUID> mentionedUsers = List.of();

    @Column(name = "is_resolved")
    @Builder.Default
    private Boolean isResolved = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resolved_by")
    private User resolvedBy;

    @Column(name = "resolved_at")
    private Instant resolvedAt;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    /**
     * Resolve the comment.
     */
    public void resolve(User resolver) {
        this.isResolved = true;
        this.resolvedBy = resolver;
        this.resolvedAt = Instant.now();
    }

    /**
     * Unresolve the comment.
     */
    public void unresolve() {
        this.isResolved = false;
        this.resolvedBy = null;
        this.resolvedAt = null;
    }

    /**
     * Check if this is a reply.
     */
    public boolean isReply() {
        return parent != null;
    }

    /**
     * Check if user is mentioned.
     */
    public boolean mentionsUser(UUID userId) {
        return mentionedUsers != null && mentionedUsers.contains(userId);
    }
}
