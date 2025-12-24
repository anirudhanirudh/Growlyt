package com.growlyt.module.website.entity;

import com.growlyt.module.user.entity.User;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.*;

/**
 * Page version entity for tracking content history.
 */
@Entity
@Table(name = "page_versions", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"page_id", "version"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PageVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "page_id", nullable = false)
    private WebsitePage page;

    // ========== Version Info ==========

    @Column(nullable = false)
    private Integer version;

    @Type(JsonType.class)
    @Column(nullable = false, columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> content = new HashMap<>();

    @Column(name = "meta_title")
    private String metaTitle;

    @Column(name = "meta_description", columnDefinition = "TEXT")
    private String metaDescription;

    // ========== Change Tracking ==========

    @Column(name = "change_summary", columnDefinition = "TEXT")
    private String changeSummary;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "changed_by")
    private User changedBy;

    @Column(name = "is_published_snapshot")
    @Builder.Default
    private Boolean isPublishedSnapshot = false;

    // ========== Timestamps ==========

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    // ========== Helper Methods ==========

    /**
     * Get the page ID.
     */
    public UUID getPageId() {
        return page != null ? page.getId() : null;
    }

    /**
     * Get the user ID who made the change.
     */
    public UUID getChangedById() {
        return changedBy != null ? changedBy.getId() : null;
    }

    /**
     * Check if this is a published snapshot.
     */
    public boolean isPublished() {
        return Boolean.TRUE.equals(isPublishedSnapshot);
    }

    /**
     * Get sections from content.
     */
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> getSections() {
        if (content == null) return new ArrayList<>();
        Object sectionsObj = content.get("sections");
        if (sectionsObj instanceof List) {
            return (List<Map<String, Object>>) sectionsObj;
        }
        return new ArrayList<>();
    }

    /**
     * Create a version snapshot from a page.
     */
    public static PageVersion fromPage(WebsitePage page, User changedBy, String changeSummary) {
        return PageVersion.builder()
                .page(page)
                .version(page.getVersion())
                .content(new HashMap<>(page.getContent()))
                .metaTitle(page.getMetaTitle())
                .metaDescription(page.getMetaDescription())
                .changeSummary(changeSummary)
                .changedBy(changedBy)
                .isPublishedSnapshot(false)
                .build();
    }

    /**
     * Create a published snapshot from a page.
     */
    public static PageVersion createPublishedSnapshot(WebsitePage page, User publishedBy) {
        return PageVersion.builder()
                .page(page)
                .version(page.getVersion())
                .content(new HashMap<>(page.getContent()))
                .metaTitle(page.getMetaTitle())
                .metaDescription(page.getMetaDescription())
                .changeSummary("Published version")
                .changedBy(publishedBy)
                .isPublishedSnapshot(true)
                .build();
    }
}
