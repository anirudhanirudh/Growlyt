package com.growlyt.module.competitor.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

/**
 * Entity representing an internal link between competitor content pages.
 * Used to build the internal link graph for hub/spoke analysis.
 */
@Entity
@Table(name = "content_links",
    uniqueConstraints = @UniqueConstraint(columnNames = {"source_content_id", "target_url"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContentLink {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competitor_id", nullable = false)
    private Competitor competitor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_content_id", nullable = false)
    private CompetitorContent sourceContent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_content_id")
    private CompetitorContent targetContent;

    @Column(name = "target_url", nullable = false, length = 2000)
    private String targetUrl;

    @Column(name = "anchor_text", length = 500)
    private String anchorText;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "link_context", columnDefinition = "link_context")
    @Builder.Default
    private LinkContext linkContext = LinkContext.BODY;

    @Column(name = "is_internal")
    @Builder.Default
    private Boolean isInternal = true;

    @Column(name = "is_nofollow")
    @Builder.Default
    private Boolean isNofollow = false;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    /**
     * Check if this is a body link (most valuable for SEO).
     */
    public boolean isBodyLink() {
        return linkContext == LinkContext.BODY;
    }

    /**
     * Check if this link should be followed by search engines.
     */
    public boolean isFollowed() {
        return !isNofollow;
    }

    /**
     * Create a new content link.
     */
    public static ContentLink create(
            Competitor competitor,
            CompetitorContent source,
            String targetUrl,
            String anchorText,
            LinkContext context,
            boolean isInternal,
            boolean isNofollow) {
        return ContentLink.builder()
                .competitor(competitor)
                .sourceContent(source)
                .targetUrl(targetUrl)
                .anchorText(anchorText)
                .linkContext(context)
                .isInternal(isInternal)
                .isNofollow(isNofollow)
                .build();
    }
}
